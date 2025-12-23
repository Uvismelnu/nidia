package com.numel.nidiabet

import android.content.Context
import androidx.room.Room

object DatabaseProvider {

    fun provide(context: Context): AppDatabase =
        Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "glucose_db"
            ).fallbackToDestructiveMigration(false)
            .build()
}
