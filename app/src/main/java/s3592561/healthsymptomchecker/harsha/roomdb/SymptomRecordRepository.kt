package s3592561.healthsymptomchecker.harsha.roomdb


import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import s3592561.healthsymptomchecker.harsha.appscreens.SymptomRecordDraft

class SymptomRecordRepository(private val dao: SymptomRecordDao) {
    val records: Flow<List<SymptomRecordDraft>> = dao.observeAll().map { entities ->
        entities.map { entity ->
            SymptomRecordDraft(
                id = entity.id,
                symptoms = entity.symptoms,
                bodyPart = entity.bodyPart,
                severity = entity.severity,
                durationDays = entity.durationDays,
                recordedAtMillis = entity.recordedAtMillis,
            )
        }
    }

    suspend fun add(record: SymptomRecordDraft) {
        dao.insert(
            SymptomRecordEntity(
                symptoms = record.symptoms,
                bodyPart = record.bodyPart,
                severity = record.severity,
                durationDays = record.durationDays,
                recordedAtMillis = record.recordedAtMillis,
            ),
        )
    }

    suspend fun delete(recordId: Long) {
        dao.delete(recordId)
    }
}
