package s3592561.healthsymptomchecker.harsha.appscreens



import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthInfoScreen(
    state: HealthInfoUiState,
    onSearch: (String) -> Unit,
    onReset: () -> Unit,
    onOpenTopic: (MedlinePlusTopic) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    val suggestions = listOf("Fever", "Headache", "Cough", "Stomach pain")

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
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Search trusted health topics", color = DarkText, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Find plain-language information from the National Library of Medicine.", color = GrayText, fontSize = 13.sp)
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("What would you like to learn about?") },
                placeholder = { Text("e.g. headache or fever") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch(query) }),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onSearch(query) },
                    enabled = query.isNotBlank() && !state.isLoading,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(13.dp),
                ) {
                    Icon(Icons.Default.Search, contentDescription = null)
                    Text("  Search MedlinePlus", fontWeight = FontWeight.SemiBold)
                }
                if (state.searched || query.isNotBlank()) {
                    TextButton(
                        onClick = {
                            query = ""
                            onReset()
                        },
                        modifier = Modifier.height(48.dp),
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Reset search")
                        Text(" Reset")
                    }
                }
            }

            if (!state.searched) {
                Text("Popular searches", color = DarkText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    suggestions.forEach { suggestion ->
                        FilterChip(
                            selected = false,
                            onClick = { query = suggestion; onSearch(suggestion) },
                            label = { Text(suggestion, fontSize = 11.sp) },
                        )
                    }
                }
            }

//            Card(
//                modifier = Modifier.fillMaxWidth(),
//                colors = CardDefaults.cardColors(containerColor = LightGreen),
//                shape = RoundedCornerShape(16.dp),
//            ) {
//                Row(
//                    Modifier.fillMaxWidth().padding(14.dp),
//                    horizontalArrangement = Arrangement.spacedBy(10.dp),
//                    verticalAlignment = Alignment.CenterVertically,
//                ) {
//                    Icon(Icons.Default.MonitorWeight, contentDescription = null, tint = HealthGreen)
//                    Column(Modifier.weight(1f)) {
//                        Text("BMI calculator", color = DarkText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
//                        Text("Estimate BMI and healthy-weight range", color = GrayText, fontSize = 11.sp)
//                    }
//                    TextButton(onClick = onBmiClick) { Text("Open", color = HealthGreen) }
//                }
//            }

            if (state.isLoading) {
                LinearProgressIndicator(Modifier.fillMaxWidth(), color = HealthGreen)
                Row(Modifier.fillMaxWidth().padding(top = 20.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(color = HealthGreen, modifier = Modifier.padding(end = 12.dp))
                    Text("Searching MedlinePlus…", color = GrayText)
                }
            } else if (state.error != null) {
                InfoStateCard(title = "Search unavailable", message = state.error)
            } else if (state.searched && state.topics.isEmpty()) {
                InfoStateCard(title = "No topics found", message = "Try a shorter or more general search term.")
            } else if (state.topics.isNotEmpty()) {
                Text("${state.topics.size} health topic${if (state.topics.size == 1) "" else "s"} found", color = GrayText, fontSize = 12.sp)
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.topics, key = { it.url }) { topic ->
                        MedlinePlusResultCard(topic) { onOpenTopic(topic) }
                    }
                }
            } else {
                InfoStateCard(
                    title = "A reliable place to start",
                    message = "Search a symptom, condition, or health topic to see matching MedlinePlus articles.",
                )
            }

            Spacer(Modifier.height(1.dp))
            Text(
                "Search text is sent to MedlinePlus to retrieve results. Content from MedlinePlus.gov, a service of the U.S. National Library of Medicine; this app is not endorsed by MedlinePlus.",
                color = GrayText,
                fontSize = 10.sp,
                lineHeight = 14.sp,
            )
        }
    }
}

@Composable
private fun MedlinePlusResultCard(topic: MedlinePlusTopic, onOpen: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(17.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(topic.title, color = DarkText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(
                topic.summary.ifBlank { "Open this MedlinePlus topic for more information." },
                color = GrayText,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Source: MedlinePlus.gov", color = HealthGreen, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                TextButton(onClick = onOpen) {
                    Text("Read article", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun InfoStateCard(title: String, message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
    ) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Default.Info, contentDescription = null, tint = HealthGreen)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = DarkText, fontWeight = FontWeight.Bold)
                Text(message, color = GrayText, fontSize = 12.sp, lineHeight = 17.sp)
            }
        }
    }
}
