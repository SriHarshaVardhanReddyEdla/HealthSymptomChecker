package s3592561.healthsymptomchecker.harsha.appscreens


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class HealthArticle(
    val symptom: String,
    val possibleCauses: String,
    val tip: String,
)

private val HealthArticles = listOf(
    HealthArticle("Fever", "A raised temperature can happen when the body responds to an infection or inflammation.", "Rest, drink fluids, and monitor your temperature. Follow local medical guidance if it is high or persistent."),
    HealthArticle("Headache", "Common contributors include dehydration, stress, missed meals, eye strain, or poor sleep.", "Drink water, rest in a quiet place, and take regular screen breaks."),
    HealthArticle("Cough", "Cough can occur with respiratory infections, allergies, asthma, or airway irritation.", "Avoid smoke and other irritants, cover coughs, and keep up with hand hygiene."),
    HealthArticle("Stomach pain", "Possible contributors include indigestion, constipation, food-related illness, or other conditions.", "Drink fluids and notice whether certain foods or activities affect your symptoms."),
    HealthArticle("Sore throat", "A sore throat may be related to a viral infection, dry air, allergies, or irritation.", "Drink fluids, avoid smoke, and wash hands often to reduce the spread of infections."),
    HealthArticle("Nausea", "Nausea can have many causes, including infections, some medicines, motion, or food-related irritation.", "Try small sips of fluid and smaller, simple meals if you can tolerate them."),
    HealthArticle("Fatigue", "Tiredness may be associated with limited sleep, stress, illness, or changes in routine.", "Keep a regular sleep schedule, hydrate, and take breaks during demanding activities."),
    HealthArticle("Runny nose", "This can occur with a common cold, allergies, or exposure to irritants.", "Wash hands, avoid known triggers, and use tissues and dispose of them safely."),
    HealthArticle("Body aches", "Aches may accompany physical exertion or common infections, among other causes.", "Rest, drink fluids, and ease back into strenuous activity as you feel better."),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthInfoScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    val articles = HealthArticles.filter { article ->
        query.isBlank() || article.symptom.contains(query.trim(), ignoreCase = true)
    }

    Scaffold(
        modifier = modifier,
        containerColor = HealthBackground,
        topBar = {
            TopAppBar(
                title = { Text("Health information", color = DarkText, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = DarkText)
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Learn about common symptoms", color = DarkText, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Explore possible causes and simple ways to care for yourself.", color = GrayText, fontSize = 13.sp)
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Search symptoms") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                shape = RoundedCornerShape(14.dp),
            )
            if (articles.isEmpty()) {
                Text("No matching information found.", color = GrayText, modifier = Modifier.padding(top = 12.dp))
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(articles, key = { it.symptom }) { article ->
                        HealthArticleCard(article)
                    }
                }
            }
        }
    }
}

@Composable
private fun HealthArticleCard(article: HealthArticle) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(article.symptom, color = HealthGreen, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("Possible causes", color = DarkText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(article.possibleCauses, color = GrayText, fontSize = 13.sp)
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Lightbulb, contentDescription = null, tint = HealthGreen)
                Column {
                    Text("Basic tip", color = DarkText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Spacer(Modifier.height(2.dp))
                    Text(article.tip, color = DarkText, fontSize = 13.sp)
                }
            }
        }
    }
}
