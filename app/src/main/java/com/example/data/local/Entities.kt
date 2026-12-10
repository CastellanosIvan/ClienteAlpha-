package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

/**
 * Representa al usuario local autenticado (modelo E-R: usuario_local).
 */
@Entity(tableName = "usuario_local")
data class UsuarioLocalEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_usuario")
    val idUsuario: Int = 0,
    val nombre: String,
    val correo: String,
    val token: String = "",
    @ColumnInfo(name = "codigo_unico")
    val codigoUnico: String = "",
    @ColumnInfo(name = "is_logged_in")
    val isLoggedIn: Boolean = true
)

/**
 * Contenido multimedia referenciado localmente (modelo E-R: contenido).
 * tipo: "pelicula", "serie", "canal"
 */
@Entity(tableName = "contenido")
data class ContenidoEntity(
    @PrimaryKey
    @ColumnInfo(name = "id_contenido")
    val idContenido: String, // e.g., "pelicula_123", "serie_45", "canal_99"
    val tipo: String,
    @ColumnInfo(name = "id_referencia")
    val idReferencia: Int,
    val titulo: String,
    val miniatura: String,
    val duracion: String = "",
    val clasificacion: String = "",
    val genero: String = "",
    @ColumnInfo(name = "stream_url")
    val streamUrl: String = "",
    @ColumnInfo(name = "container_extension")
    val containerExtension: String = "mp4"
)

/**
 * Lista de favoritos (modelo E-R: favorito).
 */
@Entity(
    tableName = "favorito",
    foreignKeys = [
        ForeignKey(
            entity = ContenidoEntity::class,
            parentColumns = ["id_contenido"],
            childColumns = ["id_contenido"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["id_contenido"], unique = true)]
)
data class FavoritoEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_favorito")
    val idFavorito: Int = 0,
    @ColumnInfo(name = "id_usuario")
    val idUsuario: Int = 1,
    @ColumnInfo(name = "id_contenido")
    val idContenido: String,
    @ColumnInfo(name = "fecha_agregado")
    val fechaAgregado: Long = System.currentTimeMillis()
)

/**
 * Lista de ver más tarde (modelo E-R: ver_mas_tarde).
 */
@Entity(
    tableName = "ver_mas_tarde",
    foreignKeys = [
        ForeignKey(
            entity = ContenidoEntity::class,
            parentColumns = ["id_contenido"],
            childColumns = ["id_contenido"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["id_contenido"], unique = true)]
)
data class VerMasTardeEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_lista")
    val idLista: Int = 0,
    @ColumnInfo(name = "id_usuario")
    val idUsuario: Int = 1,
    @ColumnInfo(name = "id_contenido")
    val idContenido: String,
    @ColumnInfo(name = "fecha_agregado")
    val fechaAgregado: Long = System.currentTimeMillis()
)

/**
 * Historial de reproducción y progreso (modelo E-R: historial).
 */
@Entity(
    tableName = "historial",
    foreignKeys = [
        ForeignKey(
            entity = ContenidoEntity::class,
            parentColumns = ["id_contenido"],
            childColumns = ["id_contenido"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["id_contenido"])]
)
data class HistorialEntity(
    @PrimaryKey
    @ColumnInfo(name = "id_historial")
    val idHistorial: String, // e.g. "pelicula_123" or "serie_45_ep_998"
    @ColumnInfo(name = "id_usuario")
    val idUsuario: Int = 1,
    @ColumnInfo(name = "id_contenido")
    val idContenido: String,
    @ColumnInfo(name = "episode_id")
    val episodeId: String? = null,
    @ColumnInfo(name = "episode_title")
    val episodeTitle: String? = null,
    @ColumnInfo(name = "season_number")
    val seasonNumber: Int? = null,
    @ColumnInfo(name = "episode_number")
    val episodeNumber: Int? = null,
    @ColumnInfo(name = "stream_url")
    val streamUrl: String = "",
    @ColumnInfo(name = "fecha_reproduccion")
    val fechaReproduccion: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "progreso_ms")
    val progresoMs: Long = 0L,
    @ColumnInfo(name = "duracion_total_ms")
    val duracionTotalMs: Long = 0L
)

/**
 * Preferencias del usuario (modelo E-R: preferencia).
 */
@Entity(tableName = "preferencia")
data class PreferenciaEntity(
    @PrimaryKey
    @ColumnInfo(name = "id_preferencia")
    val idPreferencia: Int = 1,
    @ColumnInfo(name = "id_usuario")
    val idUsuario: Int = 1,
    @ColumnInfo(name = "calidad_video")
    val calidadVideo: String = "Auto",
    val idioma: String = "Español",
    val subtitulos: Boolean = true
)

data class FavoritoConContenido(
    @Embedded val favorito: FavoritoEntity,
    @Relation(
        parentColumn = "id_contenido",
        entityColumn = "id_contenido"
    )
    val contenido: ContenidoEntity
)

data class VerMasTardeConContenido(
    @Embedded val verMasTarde: VerMasTardeEntity,
    @Relation(
        parentColumn = "id_contenido",
        entityColumn = "id_contenido"
    )
    val contenido: ContenidoEntity
)

data class HistorialConContenido(
    @Embedded val historial: HistorialEntity,
    @Relation(
        parentColumn = "id_contenido",
        entityColumn = "id_contenido"
    )
    val contenido: ContenidoEntity
)
