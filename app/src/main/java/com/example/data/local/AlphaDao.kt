package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface AlphaDao {

    // --- Usuario Local ---
    @Query("SELECT * FROM usuario_local WHERE is_logged_in = 1 ORDER BY id_usuario DESC LIMIT 1")
    fun observeCurrentUser(): Flow<UsuarioLocalEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UsuarioLocalEntity): Long

    @Query("UPDATE usuario_local SET is_logged_in = 0")
    suspend fun logoutAllUsers()

    // --- Contenido ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertContenido(contenido: ContenidoEntity)

    // --- Favoritos (HU-11) ---
    @Transaction
    @Query("SELECT * FROM favorito ORDER BY fecha_agregado DESC")
    fun observeFavoritos(): Flow<List<FavoritoConContenido>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorito WHERE id_contenido = :idContenido)")
    fun observeIsFavorito(idContenido: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM favorito WHERE id_contenido = :idContenido)")
    suspend fun isFavoritoOnce(idContenido: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorito(favorito: FavoritoEntity)

    @Query("DELETE FROM favorito WHERE id_contenido = :idContenido")
    suspend fun deleteFavorito(idContenido: String)

    // --- Ver más tarde (HU-12) ---
    @Transaction
    @Query("SELECT * FROM ver_mas_tarde ORDER BY fecha_agregado DESC")
    fun observeVerMasTarde(): Flow<List<VerMasTardeConContenido>>

    @Query("SELECT EXISTS(SELECT 1 FROM ver_mas_tarde WHERE id_contenido = :idContenido)")
    fun observeIsVerMasTarde(idContenido: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM ver_mas_tarde WHERE id_contenido = :idContenido)")
    suspend fun isVerMasTardeOnce(idContenido: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVerMasTarde(item: VerMasTardeEntity)

    @Query("DELETE FROM ver_mas_tarde WHERE id_contenido = :idContenido")
    suspend fun deleteVerMasTarde(idContenido: String)

    // --- Historial y Progreso (HU-06, HU-08) ---
    @Transaction
    @Query("SELECT * FROM historial ORDER BY fecha_reproduccion DESC LIMIT 30")
    fun observeHistorial(): Flow<List<HistorialConContenido>>

    @Query("SELECT * FROM historial WHERE id_contenido = :idContenido ORDER BY fecha_reproduccion DESC")
    fun observeHistorialForContent(idContenido: String): Flow<List<HistorialEntity>>

    @Query("SELECT * FROM historial WHERE id_historial = :idHistorial LIMIT 1")
    suspend fun getHistorialById(idHistorial: String): HistorialEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHistorial(historial: HistorialEntity)

    @Query("DELETE FROM historial")
    suspend fun clearHistorial()

    // --- Preferencias ---
    @Query("SELECT * FROM preferencia WHERE id_preferencia = 1 LIMIT 1")
    fun observePreferencias(): Flow<PreferenciaEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreferencias(preferencia: PreferenciaEntity)
}
