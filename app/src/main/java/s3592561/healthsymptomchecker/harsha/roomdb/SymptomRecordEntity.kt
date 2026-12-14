package s3592561.healthsymptomchecker.harsha.roomdb


import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "symptom_records")
@TypeConverters(SymptomListConverter::class)
data class SymptomRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val symptoms: List<String>,
    val bodyPart: String,
    val severity: Int,
    val durationDays: Int,
    val recordedAtMillis: Long,
)

/** The selectable symptom labels cannot contain this separator. */
class SymptomListConverter {
    @TypeConverter
    fun fromSymptoms(symptoms: List<String>): String = symptoms.joinToString(separator = "\u001F")

    @TypeConverter
    fun toSymptoms(value: String): List<String> =
        if (value.isEmpty()) emptyList() else value.split("\u001F")
}



@Dao
interface SymptomRecordDao {
    @Query("SELECT * FROM symptom_records ORDER BY recordedAtMillis DESC")
    fun observeAll(): Flow<List<SymptomRecordEntity>>

    @Insert
    suspend fun insert(record: SymptomRecordEntity): Long

    @Query("DELETE FROM symptom_records WHERE id = :recordId")
    suspend fun delete(recordId: Long)
}




@Database(
    entities = [SymptomRecordEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class HealthDatabase : RoomDatabase() {
    abstract fun symptomRecordDao(): SymptomRecordDao

    companion object {
        @Volatile
        private var instance: HealthDatabase? = null

        fun getInstance(context: Context): HealthDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    HealthDatabase::class.java,
                    "health_symptoms.db",
                ).build().also { instance = it }
            }
    }
}
