package com.mochi.emulator.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.mochi.emulator.database.dao.ControllerProfileDao
import com.mochi.emulator.database.dao.GameDao
import com.mochi.emulator.database.dao.SaveRamDao
import com.mochi.emulator.database.dao.SaveStateDao
import com.mochi.emulator.database.dao.ThemeDao
import com.mochi.emulator.database.entity.ConsoleEntity
import com.mochi.emulator.database.entity.ControllerProfile
import com.mochi.emulator.database.entity.Folder
import com.mochi.emulator.database.entity.Game
import com.mochi.emulator.database.entity.PlaySession
import com.mochi.emulator.database.entity.SaveRam
import com.mochi.emulator.database.entity.SaveState
import com.mochi.emulator.database.entity.ThemeEntity
import com.mochi.emulator.database.converter.Converters
import kotlinx.coroutines.flow.Flow

@Database(
    entities = [
        Game::class,
        ConsoleEntity::class,
        SaveState::class,
        SaveRam::class,
        ControllerProfile::class,
        ThemeEntity::class,
        Folder::class,
        PlaySession::class,
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao
    abstract fun saveStateDao(): SaveStateDao
    abstract fun saveRamDao(): SaveRamDao
    abstract fun controllerProfileDao(): ControllerProfileDao
    abstract fun themeDao(): ThemeDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mochi_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

@Database(
    entities = [ConsoleEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ConsoleDatabase : RoomDatabase() {
    abstract fun consoleDao(): ConsoleDao

    companion object {
        @Volatile
        private var INSTANCE: ConsoleDatabase? = null

        fun getDatabase(context: Context): ConsoleDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ConsoleDatabase::class.java,
                    "console_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

@Dao
interface ConsoleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(consoles: List<ConsoleEntity>): List<Long>

    @Update
    suspend fun update(console: ConsoleEntity): Int

    @Query("SELECT * FROM consoles ORDER BY displayOrder ASC")
    fun getAll(): Flow<List<ConsoleEntity>>

    @Query("SELECT * FROM consoles WHERE isEnabled = 1 ORDER BY displayOrder ASC")
    fun getEnabled(): Flow<List<ConsoleEntity>>

    @Query("SELECT * FROM consoles WHERE type = :type")
    suspend fun getByType(type: String): ConsoleEntity?
}