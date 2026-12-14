package com.example.aquacontrol.data.offline

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName="catalogo_offline")
data class CatalogoCache(@PrimaryKey val clave: String, val json: String, val actualizado: Long)

@Entity(tableName="operaciones_pendientes")
data class OperacionPendiente(@PrimaryKey val uuid: String, val tipo: String, val lineaId: Long,
    val json: String, val creado: Long, val idLocal: Long? = null, val foto: String? = null,
    val idRemoto: Long? = null, val estado: String = "PENDING", val motivo: String? = null)

@Dao
interface OfflineDao {
    @Query("SELECT * FROM catalogo_offline WHERE clave = :clave") suspend fun catalogo(clave: String): CatalogoCache?
    @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun guardarCatalogo(fila: CatalogoCache)
    @Insert suspend fun insertar(fila: OperacionPendiente)
    @Update suspend fun actualizar(fila: OperacionPendiente)
    @Query("SELECT * FROM operaciones_pendientes WHERE estado IN ('PENDING','RETRY') ORDER BY creado, uuid") suspend fun pendientes(): List<OperacionPendiente>
    @Query("SELECT * FROM operaciones_pendientes WHERE estado != 'SYNCED' ORDER BY creado DESC") fun observarPendientes(): Flow<List<OperacionPendiente>>
    @Query("SELECT * FROM operaciones_pendientes WHERE idLocal = :id AND tipo = 'TEMPERATURA' AND estado != 'SYNCED' LIMIT 1") suspend fun pendienteTemperatura(id: Long): OperacionPendiente?
    @Query("UPDATE operaciones_pendientes SET estado='RETRY', motivo=NULL WHERE estado='BLOCKED'") suspend fun reintentarBloqueados()
}
