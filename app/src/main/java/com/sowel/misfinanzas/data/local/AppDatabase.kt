package com.sowel.misfinanzas.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.sowel.misfinanzas.data.local.dao.AccountDao
import com.sowel.misfinanzas.data.local.dao.CategoryDao
import com.sowel.misfinanzas.data.local.dao.MovementDao
import com.sowel.misfinanzas.data.local.dao.PlanDao
import com.sowel.misfinanzas.data.local.dao.WorkspaceDao
import com.sowel.misfinanzas.data.local.entity.AccountEntity
import com.sowel.misfinanzas.data.local.entity.CategoryEntity
import com.sowel.misfinanzas.data.local.entity.MovementEntity
import com.sowel.misfinanzas.data.local.entity.PlanEntity
import com.sowel.misfinanzas.data.local.entity.WorkspaceEntity

@Database(
    entities = [WorkspaceEntity::class, AccountEntity::class, CategoryEntity::class, MovementEntity::class, PlanEntity::class],
    version = 4,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workspaceDao(): WorkspaceDao
    abstract fun accountDao(): AccountDao
    abstract fun categoryDao(): CategoryDao
    abstract fun movementDao(): MovementDao
    abstract fun planDao(): PlanDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "misfinanzas.db"
                )
                    .addMigrations(MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}