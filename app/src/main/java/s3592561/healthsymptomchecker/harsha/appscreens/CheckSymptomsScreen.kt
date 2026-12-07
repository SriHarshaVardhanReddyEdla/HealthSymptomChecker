package s3592561.healthsymptomchecker.harsha.appscreens


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class SymptomRecordDraft(
    val symptoms: List<String>,
    val bodyPart: String,
    val severity: Int,
    val durationDays: Int,
    val recordedAtMillis: Long = System.currentTimeMillis(),
)

private val CommonSymptoms = listOf(
    "Fever", "Headache", "Cough", "Stomach pain", "Sore throat",
    "Nausea", "Fatigue", "Runny nose", "Body aches", "Other",
)
private val BodyParts = listOf(
    "Head", "Chest", "Throat", "Stomach", "Back", "Arms or legs", "Whole body", "Other",
)

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun CheckSymptomsScreen(
    onBack: () -> Unit,
    onSave: (SymptomRecordDraft) -> Unit,
    modifier: Modifier = Modifier,
) {
    var search by remember { mutableStateOf("") }
    var selectedSymptoms by remember { mutableStateOf(setOf<String>()) }
    var bodyPart by remember { mutableStateOf("") }
    var bodyMenuExpanded by remember { mutableStateOf(false) }
    var severity by remember { mutableStateOf(2f) }
    var duration by remember { mutableStateOf("1") }
    var showValidation by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        containerColor = HealthBackground,
        topBar = {
            TopAppBar(
                title = { Text("Check symptoms", color = DarkText, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = DarkText)
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("What are you experiencing?", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = DarkText)
            Text("Select all symptoms that apply, then add a few details.", fontSize = 14.sp, color = GrayText)

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Search symptoms") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                shape = RoundedCornerShape(14.dp),
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Common symptoms", fontWeight = FontWeight.SemiBold, color = DarkText)
                val visibleSymptoms = CommonSymptoms.filter { it.contains(search.trim(), ignoreCase = true) }
                visibleSymptoms.chunked(2).forEach { rowSymptoms ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowSymptoms.forEach { symptom ->
                            FilterChip(
                                selected = symptom in selectedSymptoms,
                                onClick = {
                                    selectedSymptoms = if (symptom in selectedSymptoms) {
                                        selectedSymptoms - symptom
                                    } else selectedSymptoms + symptom
                                },
                                label = { Text(symptom) },
                            )
                        }
                    }
                }
                if (visibleSymptoms.isEmpty()) {
                    Text("No matching common symptoms. Try another search.", color = GrayText, fontSize = 13.sp)
                }
                if (showValidation && selectedSymptoms.isEmpty()) {
                    Text("Select at least one symptom to continue.", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Affected body part", fontWeight = FontWeight.SemiBold, color = DarkText)
                TextButton(onClick = { bodyMenuExpanded = true }) {
                    Text(bodyPart.ifBlank { "Choose a body part" }, color = HealthGreen)
                }
                DropdownMenu(expanded = bodyMenuExpanded, onDismissRequest = { bodyMenuExpanded = false }) {
                    BodyParts.forEach { part ->
                        DropdownMenuItem(
                            text = { Text(part) },
                            onClick = { bodyPart = part; bodyMenuExpanded = false },
                        )
                    }
                }
                if (showValidation && bodyPart.isBlank()) {
                    Text("Choose the affected body part.", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Severity", fontWeight = FontWeight.SemiBold, color = DarkText)
                    Text(listOf("", "Mild", "Moderate", "Severe")[severity.toInt()], color = HealthGreen, fontWeight = FontWeight.SemiBold)
                }
                Slider(value = severity, onValueChange = { severity = it }, valueRange = 1f..3f, steps = 1)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Mild", fontSize = 12.sp, color = GrayText)
                    Text("Severe", fontSize = 12.sp, color = GrayText)
                }
            }

            OutlinedTextField(
                value = duration,
                onValueChange = { duration = it.filter(Char::isDigit).take(3) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Duration (days)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
            )

            GeneralInfoCard(symptoms = selectedSymptoms.toList())

            if (showValidation && duration.toIntOrNull()?.let { it > 0 } != true) {
                Text("Enter a duration of at least one day.", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }

            Button(
                onClick = {
                    showValidation = true
                    val days = duration.toIntOrNull()
                    if (selectedSymptoms.isNotEmpty() && bodyPart.isNotBlank() && days != null && days > 0) {
                        onSave(SymptomRecordDraft(selectedSymptoms.toList(), bodyPart, severity.toInt(), days))
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("Save symptom record", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun GeneralInfoCard(symptoms: List<String>) {
    val message = when {
        symptoms.isEmpty() -> "Select symptoms to see general information and a basic self-care tip."
        symptoms.any { it in setOf("Fever", "Cough", "Sore throat", "Runny nose") } ->
            "These symptoms can occur with common infections, allergies, or irritation. Rest, drink fluids, and monitor how you feel."
        symptoms.any { it in setOf("Stomach pain", "Nausea") } ->
            "Stomach discomfort can have many causes, including food-related irritation. Sip fluids and note whether particular foods make it worse."
        symptoms.any { it == "Headache" } ->
            "Headaches may be associated with dehydration, stress, poor sleep, or other causes. Rest and drink water if appropriate."
        else -> "Symptoms can have many causes. Rest, keep hydrated, and watch for changes or worsening symptoms."
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = LightGreen),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("General information", fontWeight = FontWeight.Bold, color = DarkText)
            Text(message, color = DarkText, fontSize = 13.sp)
            Text("This is general information, not a diagnosis. Seek medical advice for severe, persistent, or concerning symptoms.", color = GrayText, fontSize = 11.sp)
        }
    }
}
