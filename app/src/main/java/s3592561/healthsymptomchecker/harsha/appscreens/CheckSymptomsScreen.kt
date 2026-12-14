package s3592561.healthsymptomchecker.harsha.appscreens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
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
    val id: Long = 0L,
)

private data class SymptomOption(val name: String, val group: String)
private data class SeverityOption(val level: Int, val label: String, val detail: String, val color: Color)
private data class SymptomGuidance(val cause: String, val tip: String)

private val SymptomOptions = listOf(
    SymptomOption("Fever", "General"),
    SymptomOption("Headache", "General"),
    SymptomOption("Fatigue", "General"),
    SymptomOption("Body aches", "General"),
    SymptomOption("Cough", "Respiratory"),
    SymptomOption("Sore throat", "Respiratory"),
    SymptomOption("Runny nose", "Respiratory"),
    SymptomOption("Stomach pain", "Digestive"),
    SymptomOption("Nausea", "Digestive"),
    SymptomOption("Other", "General"),
)
private val BodyParts = listOf("Head", "Chest", "Throat", "Stomach", "Back", "Arms or legs", "Whole body", "Other")
private val SeverityOptions = listOf(
    SeverityOption(1, "Mild", "Noticeable, manageable", Color(0xFF36A981)),
    SeverityOption(2, "Moderate", "Affecting daily activities", Color(0xFFE2A93B)),
    SeverityOption(3, "Severe", "Very difficult to manage", Color(0xFFE26F62)),
)
private val GuidanceBySymptom = mapOf(
    "Fever" to SymptomGuidance("A raised temperature can accompany infections or inflammation.", "Rest, drink fluids, and keep track of your temperature."),
    "Headache" to SymptomGuidance("Common contributors include dehydration, stress, eye strain, or poor sleep.", "Consider water, rest, and a break from screens."),
    "Cough" to SymptomGuidance("Cough can occur with respiratory infections, allergies, or airway irritation.", "Avoid smoke and other irritants; cover coughs and wash hands."),
    "Stomach pain" to SymptomGuidance("Possible contributors include indigestion, constipation, or food-related irritation.", "Sip fluids and note whether foods or activities affect it."),
    "Sore throat" to SymptomGuidance("A sore throat may be related to infection, dry air, allergies, or irritation.", "Drink fluids and avoid smoke or other irritants."),
    "Nausea" to SymptomGuidance("Nausea can have many causes, including infection, medication, or food-related irritation.", "Try small sips of fluid and smaller, simple meals if tolerated."),
    "Fatigue" to SymptomGuidance("Tiredness can be associated with limited sleep, stress, illness, or routine changes.", "Keep a regular sleep schedule and take breaks."),
    "Runny nose" to SymptomGuidance("This can occur with a cold, allergies, or exposure to irritants.", "Wash hands and avoid known triggers where possible."),
    "Body aches" to SymptomGuidance("Aches may accompany physical exertion or common infections, among other causes.", "Rest, drink fluids, and ease back into strenuous activity."),
)

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun CheckSymptomsScreen(
    onBack: () -> Unit,
    onSave: (SymptomRecordDraft) -> Unit,
    modifier: Modifier = Modifier,
) {
    var search by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf("All") }
    var selectedSymptoms by remember { mutableStateOf(setOf<String>()) }
    var bodyPart by remember { mutableStateOf("") }
    var severity by remember { mutableStateOf(2) }
    var duration by remember { mutableStateOf("1") }
    var showValidation by remember { mutableStateOf(false) }

    val visibleSymptoms = SymptomOptions.filter { option ->
        (selectedGroup == "All" || option.group == selectedGroup) &&
                option.name.contains(search.trim(), ignoreCase = true)
    }
    val durationDays = duration.toIntOrNull()
    val isValid = selectedSymptoms.isNotEmpty() && bodyPart.isNotBlank() && durationDays != null && durationDays > 0

    Scaffold(
        modifier = modifier,
        containerColor = HealthBackground,
        topBar = {
            TopAppBar(
                title = { Text("Symptom check-in", color = DarkText, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = DarkText)
                    }
                },
            )
        },
        bottomBar = {
            Surface(color = Color.White, shadowElevation = 10.dp) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp)) {
                    Button(
                        onClick = {
                            showValidation = true
                            if (isValid) {
                                onSave(
                                    SymptomRecordDraft(
                                        symptoms = selectedSymptoms.toList(),
                                        bodyPart = bodyPart,
                                        severity = severity,
                                        durationDays = durationDays!!,
                                    ),
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(15.dp),
                    ) {
                        Text("Save symptom record", fontWeight = FontWeight.Bold)
                    }
                    Text(
                        "Saved to your local history on this device.",
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        color = GrayText,
                        fontSize = 11.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            }
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(
                Modifier.fillMaxWidth()
                    .background(Brush.linearGradient(listOf(Color(0xFF208A6C), Color(0xFF43B28B))), RoundedCornerShape(22.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("HEALTH CHECK-IN", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Surface(color = Color.White.copy(alpha = 0.18f), shape = CircleShape) {
                        Text("ABOUT 1 MIN", Modifier.padding(horizontal = 10.dp, vertical = 5.dp), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text("How are you feeling?", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Text("Choose what you’re experiencing. You can select more than one.", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
            }

            SectionCard(number = "01", title = "Select symptoms", subtitle = "Choose every symptom that applies") {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Search common symptoms") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    shape = RoundedCornerShape(14.dp),
                )
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("All", "General", "Respiratory", "Digestive").forEach { group ->
                        FilterChip(selected = selectedGroup == group, onClick = { selectedGroup = group }, label = { Text(group, fontSize = 11.sp) })
                    }
                }
                if (visibleSymptoms.isEmpty()) {
                    Text("No matching symptoms. Try another search or category.", color = GrayText, fontSize = 11.sp)
                }
                visibleSymptoms.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { option ->
                            val selected = option.name in selectedSymptoms
                            Surface(
                                modifier = Modifier.weight(1f).clickable {
                                    selectedSymptoms = if (selected) selectedSymptoms - option.name else selectedSymptoms + option.name
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) LightGreen else Color(0xFFF7F9F8),
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) HealthGreen else Color(0xFFE8EEEB)),
                            ) {
                                Row(Modifier.padding(horizontal = 11.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    Text(option.name, modifier = Modifier.weight(1f), color = DarkText, fontSize = 12.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                                    if (selected) Icon(Icons.Default.Check, contentDescription = "Selected", tint = HealthGreen, modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                if (selectedSymptoms.isNotEmpty()) {
                    Text("${selectedSymptoms.size} selected", color = HealthGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                if (showValidation && selectedSymptoms.isEmpty()) ValidationMessage("Select at least one symptom.")
            }

            SectionCard(number = "02", title = "Where and how much?", subtitle = "Add context to your record") {
                Text("Affected body part", color = DarkText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                BodyParts.chunked(4).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        row.forEach { part ->
                            val selected = bodyPart == part
                            Surface(
                                modifier = Modifier.weight(1f).clickable { bodyPart = part },
                                shape = RoundedCornerShape(11.dp),
                                color = if (selected) LightGreen else Color(0xFFF7F9F8),
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) HealthGreen else Color(0xFFE8EEEB)),
                            ) {
                                Text(part, Modifier.padding(horizontal = 6.dp, vertical = 10.dp), color = if (selected) HealthGreen else DarkText, fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            }
                        }
                        repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
                if (showValidation && bodyPart.isBlank()) ValidationMessage("Choose an affected area.")

                Spacer(Modifier.height(2.dp))
                Text("Severity", color = DarkText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SeverityOptions.forEach { option ->
                        val selected = severity == option.level
                        Card(
                            modifier = Modifier.weight(1f).clickable { severity = option.level },
                            colors = CardDefaults.cardColors(containerColor = if (selected) option.color.copy(alpha = 0.12f) else Color(0xFFF7F9F8)),
                            shape = RoundedCornerShape(13.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) option.color else Color(0xFFE8EEEB)),
                        ) {
                            Column(Modifier.fillMaxWidth().padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Spacer(Modifier.size(9.dp).background(option.color, CircleShape))
                                Text(option.label, color = if (selected) option.color else DarkText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(option.detail, color = GrayText, fontSize = 9.sp, lineHeight = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            }
                        }
                    }
                }

                Text("Duration", color = DarkText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf("1" to "Today", "3" to "3 days", "7" to "1 week").forEach { (days, label) ->
                        FilterChip(selected = duration == days, onClick = { duration = days }, label = { Text(label, fontSize = 11.sp) })
                    }
                }
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it.filter(Char::isDigit).take(3) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Or enter duration in days") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                )
                if (showValidation && (durationDays == null || durationDays <= 0)) ValidationMessage("Enter a duration of at least one day.")
            }

            GuidanceCard(symptoms = selectedSymptoms.toList())

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Default.Check, contentDescription = null, tint = HealthGreen, modifier = Modifier.size(16.dp))
                Text("This check-in provides general information only. It does not diagnose a condition or replace professional care.", color = GrayText, fontSize = 11.sp, lineHeight = 15.sp)
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}

@Composable
private fun SectionCard(number: String, title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(color = LightGreen, shape = RoundedCornerShape(9.dp)) {
                    Text(number, Modifier.padding(horizontal = 9.dp, vertical = 6.dp), color = HealthGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text(title, color = DarkText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(subtitle, color = GrayText, fontSize = 11.sp)
                }
            }
            content()
        }
    }
}

@Composable
private fun GuidanceCard(symptoms: List<String>) {
    val guidance = symptoms.mapNotNull { name -> GuidanceBySymptom[name]?.let { name to it } }.take(3)
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF5F0)),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("GENERAL GUIDANCE", color = HealthGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
            Text("Possible factors and simple care", color = DarkText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            if (guidance.isEmpty()) {
                Text("Select symptoms to see general information and basic self-care tips.", color = DarkText, fontSize = 12.sp)
            } else {
                guidance.forEach { (name, info) ->
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(name, color = DarkText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(info.cause, color = GrayText, fontSize = 11.sp, lineHeight = 15.sp)
                        Text("Tip: ${info.tip}", color = DarkText, fontSize = 11.sp, lineHeight = 15.sp)
                    }
                }
            }
            Text("For severe, persistent, or worrying symptoms, contact a qualified health professional.", color = GrayText, fontSize = 10.sp, lineHeight = 14.sp)
        }
    }
}

@Composable
private fun ValidationMessage(message: String) {
    Text(message, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
}
