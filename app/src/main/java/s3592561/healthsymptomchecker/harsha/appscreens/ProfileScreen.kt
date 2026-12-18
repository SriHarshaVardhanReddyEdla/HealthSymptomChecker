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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import s3592561.healthsymptomchecker.harsha.AppUserData

private val ProfileGreen = Color(0xFF269B77)
private val ProfileInk = Color(0xFF263832)
private val ProfileMuted = Color(0xFF7E8A85)
private val ProfileBg = Color(0xFFF4F8F6)
private val ProfilePale = Color(0xFFE5F4ED)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onLogout: () -> Unit,
) {
    val context = LocalContext.current
    val email = remember(context) { AppUserData.getUserEmail(context).orEmpty().trim() }
    val userKey = remember(email) { email.replace('.', ',') }
    val userReference = remember(userKey) {
        if (userKey.isBlank()) null
        else FirebaseDatabase.getInstance().getReference("UsersData").child(userKey)
    }

    var name by remember(email) { mutableStateOf("") }
    var age by remember(email) { mutableStateOf("") }
    var heightCm by remember(email) { mutableStateOf("") }
    var weightKg by remember(email) { mutableStateOf("") }
    var isLoading by remember(email) { mutableStateOf(email.isNotBlank()) }
    var isEditing by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var saveMessage by remember { mutableStateOf<String?>(null) }
    var showValidation by remember { mutableStateOf(false) }

    LaunchedEffect(email, userReference) {
        if (email.isBlank() || userReference == null) {
            isLoading = false
            loadError = "No signed-in email was found. Please sign in again."
            return@LaunchedEffect
        }

        isLoading = true
        loadError = null
        var completed = 0
        val fields = listOf("name", "age", "height", "weight")
        fields.forEach { field ->
            userReference.child(field).get()
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val value = task.result?.value?.toString().orEmpty()
                        when (field) {
                            "name" -> name = value
                            "age" -> age = value
                            "height" -> heightCm = value
                            "weight" -> weightKg = value
                        }
                    } else if (loadError == null) {
                        loadError = "We couldn’t load your profile. Check your connection and try again."
                    }
                    completed += 1
                    if (completed == fields.size) isLoading = false
                }
        }
    }

    val ageValue = age.toIntOrNull()
    val heightValue = heightCm.toDoubleOrNull()
    val weightValue = weightKg.toDoubleOrNull()
    val validationMessage = when {
        name.isBlank() -> "Enter your name."
        ageValue == null || ageValue !in 1..120 -> "Enter an age between 1 and 120."
        heightCm.isNotBlank() && (heightValue == null || heightValue !in 30.0..260.0) -> "Enter a height between 30 and 260 cm."
        weightKg.isNotBlank() && (weightValue == null || weightValue !in 1.0..500.0) -> "Enter a weight between 1 and 500 kg."
        else -> null
    }
    val canCalculateBmi = heightValue != null && weightValue != null && heightValue > 0 && weightValue > 0
    val bmi = if (canCalculateBmi) weightValue!! / (heightValue!! / 100.0).let { it * it } else null

    Scaffold(
        modifier = modifier,
        containerColor = ProfileBg,
        topBar = {
            TopAppBar(
                title = { Text("My profile", color = ProfileInk, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = ProfileInk)
                    }
                },
                actions = {
                    if (!isEditing && !isLoading && email.isNotBlank()) {
                        IconButton(onClick = { isEditing = true; saveMessage = null }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit profile", tint = ProfileGreen)
                        }
                    }

                    IconButton(onClick = onLogout) {
                        Icon(
                            Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Log out",
                            tint = ProfileInk
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(
                Modifier.fillMaxWidth()
                    .background(Brush.linearGradient(listOf(Color(0xFF208A6C), Color(0xFF43B28B))), RoundedCornerShape(23.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    val initials = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.take(2).joinToString("") { it.first().uppercase() }.ifBlank { "U" }
                    Surface(color = Color.White.copy(alpha = 0.2f), shape = CircleShape, modifier = Modifier.size(62.dp)) {
                        BoxContentInitial(initials)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(name.ifBlank { "Your profile" }, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(email.ifBlank { "Not signed in" }, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Text("Keep your health details up to date", color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp)
            }

            if (isLoading) {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                    Row(Modifier.fillMaxWidth().padding(20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(color = ProfileGreen, modifier = Modifier.size(24.dp))
                        Text("Loading your profile…", color = ProfileMuted)
                    }
                }
            } else if (loadError != null) {
                ProfileMessageCard(loadError!!, isError = true)
            } else if (isEditing) {
                ProfileEditCard(
                    name = name,
                    onNameChange = { name = it; saveMessage = null },
                    age = age,
                    onAgeChange = { age = it.filter(Char::isDigit).take(3); saveMessage = null },
                    heightCm = heightCm,
                    onHeightChange = { heightCm = it.decimalInput().take(6); saveMessage = null },
                    weightKg = weightKg,
                    onWeightChange = { weightKg = it.decimalInput().take(6); saveMessage = null },
                    showValidation = showValidation,
                    validationMessage = validationMessage,
                    isSaving = isSaving,
                    onCancel = {
                        isEditing = false
                        showValidation = false
                        saveMessage = null
                        // Reload values in case a remote update arrived while editing.
                        isLoading = true
                        userReference?.let { reloadProfile(it, { n, a, h, w -> name = n; age = a; heightCm = h; weightKg = w; isLoading = false }, { loadError = it; isLoading = false }) }
                    },
                    onSave = {
                        showValidation = true
                        if (validationMessage == null && userReference != null) {
                            isSaving = true
                            saveMessage = null
                            val updates = mapOf(
                                "name" to name.trim(),
                                "age" to age.trim(),
                                "height" to heightCm.trim(),
                                "weight" to weightKg.trim(),
                            )
                            userReference.updateChildren(updates)
                                .addOnSuccessListener {
                                    isSaving = false
                                    isEditing = false
                                    showValidation = false
                                    saveMessage = "Profile updated successfully."
                                }
                                .addOnFailureListener {
                                    isSaving = false
                                    saveMessage = "We couldn’t update your profile. Please try again."
                                }
                        }
                    },
                )
            } else {
                ProfileDetailsCard(name = name, age = age, heightCm = heightCm, weightKg = weightKg)
                bmi?.let { ProfileBmiCard(it) }
                if (saveMessage != null) ProfileMessageCard(saveMessage!!, isError = false)
                if (name.isBlank() && age.isBlank() && heightCm.isBlank() && weightKg.isBlank()) {
                    ProfileMessageCard("Your profile details aren’t set up yet. Tap Edit to add them.", isError = false)
                }
                Button(
                    onClick = { isEditing = true; showValidation = false; saveMessage = null },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(15.dp),
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Text("  Edit profile", fontWeight = FontWeight.Bold)
                }
            }

            if (!isEditing && !isLoading && loadError == null) {
                Text(
                    "Your profile details are stored in your Health Wise account. Your password isn’t shown or changed here.",
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 3.dp),
                    color = ProfileMuted,
                    fontSize = 11.sp,
                )
            }
        }
    }
}

@Composable
private fun BoxContentInitial(initials: String) {
    androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
        Text(initials, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ProfileDetailsCard(name: String, age: String, heightCm: String, weightKg: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Personal details", color = ProfileInk, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            ProfileValueRow("Full name", name.ifBlank { "Not added" })
            ProfileValueRow("Age", age.ifBlank { "Not added" }.let { if (it == "Not added") it else "$it years" })
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ProfileMetricCard("HEIGHT", heightCm.ifBlank { "—" }, if (heightCm.isBlank()) "Add height" else "cm", Icons.Default.Straighten, Modifier.weight(1f))
                ProfileMetricCard("WEIGHT", weightKg.ifBlank { "—" }, if (weightKg.isBlank()) "Add weight" else "kg", Icons.Default.MonitorWeight, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ProfileValueRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, color = ProfileMuted, fontSize = 11.sp)
        Text(value, color = ProfileInk, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ProfileMetricCard(label: String, value: String, unit: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = ProfileBg), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(icon, contentDescription = null, tint = ProfileGreen, modifier = Modifier.size(15.dp))
                Text(label, color = ProfileMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp)
            }
            Text(value, color = ProfileInk, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text(unit, color = ProfileMuted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun ProfileBmiCard(bmi: Double) {
    val (category, color) = when {
        bmi < 18.5 -> "Below standard adult range" to Color(0xFFE09A63)
        bmi < 25 -> "Standard adult range" to ProfileGreen
        bmi < 30 -> "Above standard adult range" to Color(0xFFD39A37)
        else -> "High standard adult range" to Color(0xFFE27E63)
    }
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = ProfilePale), shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Icons.Default.Favorite, contentDescription = null, tint = color)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("BMI estimate", color = ProfileInk, fontWeight = FontWeight.Bold)
                Text(category, color = color, fontSize = 12.sp)
            }
            Text(String.format(java.util.Locale.getDefault(), "%.1f", bmi), color = color, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Text("Standard adult screening estimate, not a diagnosis.", Modifier.padding(start = 48.dp, end = 16.dp, bottom = 14.dp), color = ProfileMuted, fontSize = 10.sp)
    }
}

@Composable
private fun ProfileEditCard(
    name: String,
    onNameChange: (String) -> Unit,
    age: String,
    onAgeChange: (String) -> Unit,
    heightCm: String,
    onHeightChange: (String) -> Unit,
    weightKg: String,
    onWeightChange: (String) -> Unit,
    showValidation: Boolean,
    validationMessage: String?,
    isSaving: Boolean,
    onCancel: () -> Unit,
    onSave: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Update your details", color = ProfileInk, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text("Your email is used to identify your account and can’t be changed here.", color = ProfileMuted, fontSize = 11.sp)
            OutlinedTextField(value = name, onValueChange = onNameChange, modifier = Modifier.fillMaxWidth(), label = { Text("Full name") }, singleLine = true, shape = RoundedCornerShape(13.dp))
            OutlinedTextField(value = age, onValueChange = onAgeChange, modifier = Modifier.fillMaxWidth(), label = { Text("Age") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(13.dp))
            OutlinedTextField(value = heightCm, onValueChange = onHeightChange, modifier = Modifier.fillMaxWidth(), label = { Text("Height (cm)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = RoundedCornerShape(13.dp))
            OutlinedTextField(value = weightKg, onValueChange = onWeightChange, modifier = Modifier.fillMaxWidth(), label = { Text("Weight (kg)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = RoundedCornerShape(13.dp))
            if (showValidation && validationMessage != null) {
                Text(validationMessage, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TextButton(onClick = onCancel, enabled = !isSaving, modifier = Modifier.weight(1f)) { Text("Cancel") }
                Button(onClick = onSave, enabled = !isSaving, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                    if (isSaving) CircularProgressIndicator(modifier = Modifier.size(17.dp), strokeWidth = 2.dp)
                    else Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(17.dp))
                    Text(if (isSaving) " Saving" else " Save", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ProfileMessageCard(message: String, isError: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = if (isError) Color(0xFFFFEFED) else ProfilePale),
        shape = RoundedCornerShape(15.dp),
    ) {
        Text(message, Modifier.padding(15.dp), color = if (isError) MaterialTheme.colorScheme.error else ProfileInk, fontSize = 12.sp)
    }
}

private fun reloadProfile(
    reference: DatabaseReference,
    onLoaded: (String, String, String, String) -> Unit,
    onFailure: (String) -> Unit,
) {
    val values = mutableMapOf<String, String>()
    val fields = listOf("name", "age", "height", "weight")
    var completed = 0
    fields.forEach { field ->
        reference.child(field).get().addOnCompleteListener { task ->
            if (task.isSuccessful) values[field] = task.result?.value?.toString().orEmpty()
            else onFailure("We couldn’t reload your profile. Please try again.")
            completed += 1
            if (completed == fields.size && fields.all { values.containsKey(it) }) {
                onLoaded(values["name"].orEmpty(), values["age"].orEmpty(), values["height"].orEmpty(), values["weight"].orEmpty())
            }
        }
    }
}

private fun String.decimalInput(): String {
    val filtered = filter { it.isDigit() || it == '.' }
    val firstDot = filtered.indexOf('.')
    return if (firstDot < 0) filtered else filtered.substring(0, firstDot + 1) + filtered.substring(firstDot + 1).replace(".", "")
}
