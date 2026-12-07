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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MedicalInformation
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class HistoryRange(val label: String, val durationMillis: Long?) {
    All("All", null),
    Today("Today", 24L * 60 * 60 * 1000),
    Week("7 days", 7L * 24 * 60 * 60 * 1000),
    Month("30 days", 30L * 24 * 60 * 60 * 1000),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SymptomHistoryScreen(
    records: List<SymptomRecordDraft>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedRange by remember { mutableStateOf(HistoryRange.All) }
    val now = System.currentTimeMillis()
    val filteredRecords = records.filter { record ->
        val duration = selectedRange.durationMillis
        duration == null || record.recordedAtMillis >= now - duration
    }.sortedByDescending { it.recordedAtMillis }

    Scaffold(
        modifier = modifier,
        containerColor = HealthBackground,
        topBar = {
            TopAppBar(
                title = { Text("Symptom history", color = DarkText, fontWeight = FontWeight.Bold) },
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = HealthGreen)
                Text("  Filter by date", color = DarkText, fontWeight = FontWeight.SemiBold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HistoryRange.values().forEach { range ->
                    FilterChip(
                        selected = selectedRange == range,
                        onClick = { selectedRange = range },
                        label = { Text(range.label) },
                    )
                }
            }

            if (filteredRecords.isEmpty()) {
                HistoryEmptyState(hasAnyRecords = records.isNotEmpty())
            } else {
                Text("${filteredRecords.size} record${if (filteredRecords.size == 1) "" else "s"}", color = GrayText, fontSize = 13.sp)
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(filteredRecords) { record ->
                        HistoryRecordCard(record)
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryRecordCard(record: SymptomRecordDraft) {
    val severityLabel = when (record.severity) {
        1 -> "Mild"
        2 -> "Moderate"
        else -> "Severe"
    }
    val date = remember(record.recordedAtMillis) {
        SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.getDefault()).format(Date(record.recordedAtMillis))
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Default.MedicalInformation, contentDescription = null, tint = HealthGreen)
                Column(Modifier.weight(1f)) {
                    Text(record.symptoms.joinToString(", "), color = DarkText, fontWeight = FontWeight.Bold)
                    Text(date, color = GrayText, fontSize = 12.sp)
                }
                Text(
                    severityLabel,
                    modifier = Modifier.background(LightGreen, CircleShape).padding(horizontal = 10.dp, vertical = 5.dp),
                    color = HealthGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Affected area: ${record.bodyPart}", color = DarkText, fontSize = 13.sp)
                Text("${record.durationDays} day${if (record.durationDays == 1) "" else "s"}", color = GrayText, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun HistoryEmptyState(hasAnyRecords: Boolean) {
    Column(
        Modifier.fillMaxWidth().padding(top = 38.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            if (hasAnyRecords) Icons.Default.CalendarMonth else Icons.Default.FavoriteBorder,
            contentDescription = null,
            tint = HealthGreen,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            if (hasAnyRecords) "No records in this date range" else "No symptom records yet",
            color = DarkText,
            fontWeight = FontWeight.Bold,
        )
        Text(
            if (hasAnyRecords) "Choose another date filter to see your records." else "Records you save will appear here.",
            color = GrayText,
            fontSize = 12.sp,
        )
    }
}
