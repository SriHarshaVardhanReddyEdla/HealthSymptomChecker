package s3592561.healthsymptomchecker.harsha.appscreens


import android.os.Build
import android.text.Html
import android.net.Uri
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

data class MedlinePlusTopic(
    val title: String,
    val summary: String,
    val url: String,
)

class MedlinePlusRepository {
    private data class CachedTopics(val savedAt: Long, val topics: List<MedlinePlusTopic>)
    private val cache = mutableMapOf<String, CachedTopics>()

    suspend fun search(query: String): List<MedlinePlusTopic> = withContext(Dispatchers.IO) {
        val normalized = query.trim().lowercase(Locale.ROOT)
        val cachedTopics = synchronized(cache) {
            cache[normalized]?.takeIf { System.currentTimeMillis() - it.savedAt < CACHE_TTL_MILLIS }?.topics
        }
        if (cachedTopics != null) return@withContext cachedTopics

        val uri = Uri.parse(BASE_URL).buildUpon()
            .appendQueryParameter("db", "healthTopics")
            .appendQueryParameter("term", query.trim())
            .appendQueryParameter("rettype", "brief")
            .appendQueryParameter("retmax", "10")
            .appendQueryParameter("tool", "healthwiseapp")
            .build()
        val connection = (URL(uri.toString()).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 15_000
            setRequestProperty("Accept", "application/xml")
            instanceFollowRedirects = true
        }

        try {
            val status = connection.responseCode
            if (status !in 200..299) throw IOException("MedlinePlus search failed (HTTP $status). Please try again.")
            val topics = connection.inputStream.use(::parseTopics)
            synchronized(cache) { cache[normalized] = CachedTopics(System.currentTimeMillis(), topics) }
            topics
        } finally {
            connection.disconnect()
        }
    }

    private fun parseTopics(input: java.io.InputStream): List<MedlinePlusTopic> {
        val parser = XmlPullParserFactory.newInstance().newPullParser().apply {
            setInput(input, "UTF-8")
        }
        val results = mutableListOf<MedlinePlusTopic>()
        var inDocument = false
        var url = ""
        var title = ""
        var snippet = ""

        while (parser.eventType != XmlPullParser.END_DOCUMENT) {
            when (parser.eventType) {
                XmlPullParser.START_TAG -> when (parser.name) {
                    "document" -> {
                        inDocument = true
                        url = parser.getAttributeValue(null, "url").orEmpty()
                        title = ""
                        snippet = ""
                    }
                    "content" -> if (inDocument) {
                        val name = parser.getAttributeValue(null, "name").orEmpty().lowercase(Locale.ROOT)
                        val text = readContentText(parser)
                        when (name) {
                            "title" -> title = toPlainText(text)
                            "snippet" -> snippet = toPlainText(text)
                            "fullsummary" -> if (snippet.isBlank()) snippet = toPlainText(text)
                        }
                    }
                }
                XmlPullParser.END_TAG -> if (parser.name == "document" && inDocument) {
                    if (title.isNotBlank() && url.startsWith("https://medlineplus.gov/")) {
                        results += MedlinePlusTopic(title = title, summary = snippet, url = url)
                    }
                    inDocument = false
                }
            }
            parser.next()
        }
        return results
    }

    /** Flattens the nested highlighting tags used inside MedlinePlus XML content. */
    private fun readContentText(parser: XmlPullParser): String {
        val text = StringBuilder()
        var depth = 1
        while (depth > 0) {
            when (parser.next()) {
                XmlPullParser.START_TAG -> {
                    depth++
                    text.append(' ')
                }
                XmlPullParser.TEXT, XmlPullParser.CDSECT -> text.append(parser.text).append(' ')
                XmlPullParser.END_TAG -> depth--
            }
        }
        return text.toString().replace(Regex("\\s+"), " ").trim()
    }

    @Suppress("DEPRECATION")
    private fun toPlainText(value: String): String {
        val decoded = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            Html.fromHtml(value, Html.FROM_HTML_MODE_COMPACT).toString()
        } else {
            Html.fromHtml(value).toString()
        }
        return decoded.replace(Regex("\\s+"), " ").trim()
    }

    private companion object {
        const val BASE_URL = "https://wsearch.nlm.nih.gov/ws/query"
        const val CACHE_TTL_MILLIS = 24L * 60 * 60 * 1000
    }
}
