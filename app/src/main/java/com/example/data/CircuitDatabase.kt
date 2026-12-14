package com.example.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.model.CircuitComponent
import com.example.model.WireConnection
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Entity(tableName = "circuit_projects")
data class CircuitProjectEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val componentsJson: String,
    val wiresJson: String,
    val updatedAt: Long = System.currentTimeMillis()
)

class CircuitTypeConverters {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    @TypeConverter
    fun fromComponents(components: List<CircuitComponent>): String {
        return json.encodeToString(components)
    }

    @TypeConverter
    fun toComponents(jsonStr: String): List<CircuitComponent> {
        return try {
            json.decodeFromString(jsonStr)
        } catch (e: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun fromWires(wires: List<WireConnection>): String {
        return json.encodeToString(wires)
    }

    @TypeConverter
    fun toWires(jsonStr: String): List<WireConnection> {
        return try {
            json.decodeFromString(jsonStr)
        } catch (e: Exception) {
            emptyList()
        }
    }
}

@Dao
interface CircuitProjectDao {
    @Query("SELECT * FROM circuit_projects ORDER BY updatedAt DESC")
    fun getAllProjects(): Flow<List<CircuitProjectEntity>>

    @Query("SELECT * FROM circuit_projects WHERE id = :id")
    suspend fun getProjectById(id: String): CircuitProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProject(project: CircuitProjectEntity)

    @Query("DELETE FROM circuit_projects WHERE id = :id")
    suspend fun deleteProject(id: String)
}

@Database(entities = [CircuitProjectEntity::class], version = 1, exportSchema = false)
@TypeConverters(CircuitTypeConverters::class)
abstract class AppCircuitDatabase : RoomDatabase() {
    abstract fun circuitProjectDao(): CircuitProjectDao
}
