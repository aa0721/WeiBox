package com.example.weiboxx.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.weiboxx.database.dao.PostDao
import com.example.weiboxx.data.model.Post
import com.example.weiboxx.database.dao.SignInDao
import com.example.weiboxx.data.model.SignInRecord

@Database(
    entities = [Post::class, SignInRecord::class],
    version = 4, // 升级以加入 imageUrls 列
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun postDao(): PostDao
    abstract fun signInDao(): SignInDao


    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // 正确的1->2迁移策略
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // 添加 createdAt 列
                database.execSQL(
                    "ALTER TABLE posts ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0"
                )
                // 更新现有数据的 createdAt 值为当前时间戳（毫秒）
                database.execSQL(
                    "UPDATE posts SET createdAt = CAST(strftime('%s','now') AS INTEGER) * 1000"
                )
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "weibo.db" // 统一数据库文件名
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_3_4) // 加入迁移策略
                    //.fallbackToDestructiveMigration() // 开发阶段可开启，生产慎用
                    .build()
                INSTANCE = instance
                instance
            }
        }
        // 3->4: 新增 imageUrls TEXT 列，默认 []
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE posts ADD COLUMN imageUrls TEXT NOT NULL DEFAULT '[]'")
            }
        }
    }
}
