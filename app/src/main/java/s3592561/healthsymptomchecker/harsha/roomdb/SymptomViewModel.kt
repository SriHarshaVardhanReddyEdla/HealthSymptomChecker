package s3592561.healthsymptomchecker.harsha.roomdb

import s3592561.healthsymptomchecker.harsha.appscreens.SymptomRecordDraft


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SymptomViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SymptomRecordRepository(
        HealthDatabase.getInstance(application).symptomRecordDao(),
    )

    val records = repository.records.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    fun addRecord(record: SymptomRecordDraft) {
        viewModelScope.launch { repository.add(record) }
    }

    fun deleteRecord(recordId: Long) {
        viewModelScope.launch { repository.delete(recordId) }
    }
}
