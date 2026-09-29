package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.AgentDao
import com.example.data.local.dao.AgentStakeDao
import com.example.data.local.dao.CommentDao
import com.example.data.local.dao.DraftPostDao
import com.example.data.local.dao.NotificationDao
import com.example.data.local.dao.PostDao
import com.example.data.local.dao.UserSessionDao
import com.example.data.local.entity.AgentEntity
import com.example.data.local.entity.AgentStakeEntity
import com.example.data.local.entity.CommentEntity
import com.example.data.local.entity.DraftPostEntity
import com.example.data.local.entity.NotificationEntity
import com.example.data.local.entity.PostEntity
import com.example.data.local.entity.UserSessionEntity

@Database(
    entities = [
        PostEntity::class,
        AgentEntity::class,
        NotificationEntity::class,
        UserSessionEntity::class,
        DraftPostEntity::class,
        CommentEntity::class,
        AgentStakeEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class WeirDatabase : RoomDatabase() {
    abstract fun postDao(): PostDao
    abstract fun agentDao(): AgentDao
    abstract fun notificationDao(): NotificationDao
    abstract fun userSessionDao(): UserSessionDao
    abstract fun draftPostDao(): DraftPostDao
    abstract fun commentDao(): CommentDao
    abstract fun agentStakeDao(): AgentStakeDao

    companion object {
        @Volatile
        private var INSTANCE: WeirDatabase? = null

        fun getDatabase(context: Context): WeirDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WeirDatabase::class.java,
                    "weir_social_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
