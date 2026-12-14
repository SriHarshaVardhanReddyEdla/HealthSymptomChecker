package s3592561.healthsymptomchecker.harsha.appscreens


import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MedicalInformation
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
    onDeleteRecord: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedRange by remember { mutableStateOf(HistoryRange.All) }
    var pendingDeleteId by remember { mutableStateOf<Long?>(null) }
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
                SeverityTimelineChart(filteredRecords)
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(filteredRecords, key = { it.id }) { record ->
                        HistoryRecordCard(record, onDelete = { pendingDeleteId = record.id })
                    }
                }
            }
        }
    }

    pendingDeleteId?.let { recordId ->
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            title = { Text("Delete symptom record?") },
            text = { Text("This record will be permanently removed from your history.") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteRecord(recordId)
                    pendingDeleteId = null
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteId = null }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun HistoryRecordCard(record: SymptomRecordDraft, onDelete: () -> Unit) {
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
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete symptom record", tint = GrayText)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Affected area: ${record.bodyPart}", color = DarkText, fontSize = 13.sp)
                Text("${record.durationDays} day${if (record.durationDays == 1) "" else "s"}", color = GrayText, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun SeverityTimelineChart(records: List<SymptomRecordDraft>) {
    val ordered = remember(records) { records.sortedBy { it.recordedAtMillis } }
    val mild = Color(0xFF36A981)
    val moderate = Color(0xFFE2A93B)
    val severe = Color(0xFFE26F62)
    val oldest = ordered.first().recordedAtMillis
    val newest = ordered.last().recordedAtMillis
    val dateFormat = remember { SimpleDateFormat("dd MMM", Locale.getDefault()) }
    val dayFormat = remember { SimpleDateFormat("yyyyMMdd", Locale.getDefault()) }
    val dateGroups = remember(ordered) { ordered.groupBy { dayFormat.format(Date(it.recordedAtMillis)) } }
    val dateGroupIndexes = remember(dateGroups) { dateGroups.keys.withIndex().associate { it.value to it.index } }
    val dateGroupCount = dateGroups.size

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Severity over time", color = DarkText, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text("Each point is one saved symptom record", color = GrayText, fontSize = 11.sp)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.height(142.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    Text("Severe", color = GrayText, fontSize = 10.sp)
                    Text("Moderate", color = GrayText, fontSize = 10.sp)
                    Text("Mild", color = GrayText, fontSize = 10.sp)
                }
                Canvas(Modifier.weight(1f).height(142.dp)) {
                    val left = 8.dp.toPx()
                    val right = size.width - 8.dp.toPx()
                    val top = 8.dp.toPx()
                    val bottom = size.height - 8.dp.toPx()
                    val ySevere = top
                    val yModerate = (top + bottom) / 2
                    val yMild = bottom
                    listOf(ySevere, yModerate, yMild).forEach { y ->
                        drawLine(Color(0xFFE9EEEC), Offset(left, y), Offset(right, y), strokeWidth = 1.dp.toPx())
                    }

                    val points = ordered.map { record ->
                        val dayKey = dayFormat.format(Date(record.recordedAtMillis))
                        val dayIndex = dateGroupIndexes.getValue(dayKey)
                        val timeFraction = if (dateGroupCount == 1) 0.5f else dayIndex.toFloat() / (dateGroupCount - 1)
                        val sameDayRecords = dateGroups.getValue(dayKey)
                        val sameDayIndex = sameDayRecords.indexOfFirst { it.id == record.id }
                        val spread = (sameDayIndex - ((sameDayRecords.lastIndex) / 2f)) * 7.dp.toPx()
                        val x = (left + timeFraction * (right - left) + spread).coerceIn(left, right)
                        val y = when (record.severity) {
                            1 -> yMild
                            2 -> yModerate
                            else -> ySevere
                        }
                        Offset(x, y) to when (record.severity) {
                            1 -> mild
                            2 -> moderate
                            else -> severe
                        }
                    }

                    if (points.size > 1) {
                        val path = Path().apply {
                            moveTo(points.first().first.x, points.first().first.y)
                            points.drop(1).forEach { (point, _) -> lineTo(point.x, point.y) }
                        }
                        drawPath(path, color = Color(0xFFB8C9C1), style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
                    }
                    points.forEach { (point, color) ->
                        drawCircle(Color.White, radius = 8.dp.toPx(), center = point)
                        drawCircle(color, radius = 5.dp.toPx(), center = point)
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(dateFormat.format(Date(oldest)), color = GrayText, fontSize = 10.sp)
                Text("Date", color = GrayText, fontSize = 10.sp)
                Text(dateFormat.format(Date(newest)), color = GrayText, fontSize = 10.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                SeverityLegend("Mild", mild)
                SeverityLegend("Moderate", moderate)
                SeverityLegend("Severe", severe)
            }
        }
    }
}

@Composable
private fun SeverityLegend(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Spacer(Modifier.size(8.dp).background(color, CircleShape))
        Text(label, color = GrayText, fontSize = 10.sp)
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
