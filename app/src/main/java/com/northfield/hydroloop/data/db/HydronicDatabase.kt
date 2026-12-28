package com.northfield.hydroloop.data.db

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import com.northfield.hydroloop.domain.FloorConstruction
import com.northfield.hydroloop.domain.FloorCovering
import com.northfield.hydroloop.domain.GlycolMix
import com.northfield.hydroloop.domain.PexSize
import com.northfield.hydroloop.domain.TubingSpacing
import com.northfield.hydroloop.domain.ZoneInput
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val glycolMix: String = GlycolMix.WATER_0.name,
    val maxLoopCapFt: Double = 300.0,
    val updatedAtMs: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "zones",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["projectId"])],
)
data class ZoneEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val name: String,
    val lengthFt: Double,
    val widthFt: Double,
    val targetBtuPerSqFt: Double,
    val floorConstruction: String,
    val floorCovering: String,
    val tubingSpacing: String,
    val pexSize: String,
    val deltaTF: Double,
    val leaderLengthFt: Double,
    val sortOrder: Int,
) {
    fun toDomain(): ZoneInput = ZoneInput(
        id = id,
        name = name,
        lengthFt = lengthFt,
        widthFt = widthFt,
        targetBtuPerSqFt = targetBtuPerSqFt,
        floorConstruction = runCatching { FloorConstruction.valueOf(floorConstruction) }
            .getOrDefault(FloorConstruction.SLAB_ON_GRADE),
        floorCovering = runCatching { FloorCovering.valueOf(floorCovering) }
            .getOrDefault(FloorCovering.CERAMIC_TILE),
        tubingSpacing = runCatching { TubingSpacing.valueOf(tubingSpacing) }
            .getOrDefault(TubingSpacing.SPACING_9_IN),
        pexSize = runCatching { PexSize.valueOf(pexSize) }
            .getOrDefault(PexSize.PEX_HALF_INCH),
        deltaTF = deltaTF,
        leaderLengthFt = leaderLengthFt,
    )

    companion object {
        fun fromDomain(projectId: String, zone: ZoneInput, sortOrder: Int): ZoneEntity = ZoneEntity(
            id = zone.id,
            projectId = projectId,
            name = zone.name,
            lengthFt = zone.lengthFt,
            widthFt = zone.widthFt,
            targetBtuPerSqFt = zone.targetBtuPerSqFt,
            floorConstruction = zone.floorConstruction.name,
            floorCovering = zone.floorCovering.name,
            tubingSpacing = zone.tubingSpacing.name,
            pexSize = zone.pexSize.name,
            deltaTF = zone.deltaTF,
            leaderLengthFt = zone.leaderLengthFt,
            sortOrder = sortOrder,
        )
    }
}

@Dao
interface HydronicDao {
    @Query("SELECT * FROM projects ORDER BY updatedAtMs DESC")
    fun observeProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects ORDER BY updatedAtMs DESC")
    suspend fun getAllProjects(): List<ProjectEntity>

    @Query("SELECT * FROM zones WHERE projectId = :projectId ORDER BY sortOrder ASC")
    fun observeZonesForProject(projectId: String): Flow<List<ZoneEntity>>

    @Query("SELECT * FROM zones WHERE projectId = :projectId ORDER BY sortOrder ASC")
    suspend fun getZonesForProject(projectId: String): List<ZoneEntity>

    @Upsert
    suspend fun upsertProject(project: ProjectEntity)

    @Upsert
    suspend fun upsertZone(zone: ZoneEntity)

    @Upsert
    suspend fun upsertZones(zones: List<ZoneEntity>)

    @Query("DELETE FROM zones WHERE id = :zoneId")
    suspend fun deleteZone(zoneId: String)

    @Query("DELETE FROM zones WHERE projectId = :projectId")
    suspend fun deleteZonesForProject(projectId: String)

    @Query("DELETE FROM projects WHERE id = :projectId")
    suspend fun deleteProject(projectId: String)
}

@Database(
    entities = [ProjectEntity::class, ZoneEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class HydronicDatabase : RoomDatabase() {
    abstract fun hydronicDao(): HydronicDao

    companion object {
        @Volatile
        private var instance: HydronicDatabase? = null

        fun getInstance(context: Context): HydronicDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    HydronicDatabase::class.java,
                    "hydroloop.db",
                ).build().also { instance = it }
            }
        }
    }
}
