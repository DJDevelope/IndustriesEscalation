package com.smartbusiness.industriesescalation.data

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.smartbusiness.industriesescalation.data.dao.BreakdownReportDao
import com.smartbusiness.industriesescalation.data.dao.HierarchyDao
import com.smartbusiness.industriesescalation.data.dao.ReportDao
import com.smartbusiness.industriesescalation.data.dao.UserDao
import com.smartbusiness.industriesescalation.data.entity.BreakdownReport
import com.smartbusiness.industriesescalation.data.entity.Hierarchy
import com.smartbusiness.industriesescalation.data.entity.Machine
import com.smartbusiness.industriesescalation.data.entity.Report
import com.smartbusiness.industriesescalation.data.entity.User



@Database(entities = [User::class, Machine::class, Report::class, Hierarchy::class, BreakdownReport::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun reportDao(): ReportDao
    abstract fun hierarchyDao(): HierarchyDao
    abstract fun breakdownReportDao(): BreakdownReportDao


    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "machine_check_db"
                )
                    .fallbackToDestructiveMigration()  // Remove in production
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
