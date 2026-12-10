package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UsuarioLocalEntity::class,
        ContenidoEntity::class,
        FavoritoEntity::class,
        VerMasTardeEntity::class,
        HistorialEntity::class,
        PreferenciaEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AlphaDatabase : RoomDatabase() {
    abstract fun alphaDao(): AlphaDao

    companion object {
        @Volatile
        private var INSTANCE: AlphaDatabase? = null

        fun getInstance(context: Context): AlphaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AlphaDatabase::class.java,
                    "alpha_plus_local.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
