package com.example.appvoltio.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.example.appvoltio.model.Equipo
import kotlinx.coroutines.flow.Flow

@Dao
interface EquipoDao {

    @Query("SELECT * FROM equipo ORDER BY codigo COLLATE NOCASE")
    fun observarTodos(): Flow<List<Equipo>>

    @Query("SELECT * FROM equipo WHERE id = :id")
    fun observarPorId(id: Int): Flow<Equipo?>

    @Upsert
    suspend fun upsert(equipo: Equipo)

    @Upsert
    suspend fun upsertTodos(equipos: List<Equipo>)

    @Query("DELETE FROM equipo WHERE id NOT IN (:ids)")
    suspend fun eliminarFueraDe(ids: List<Int>)

    @Query("DELETE FROM equipo")
    suspend fun eliminarTodos()

    @Delete
    suspend fun eliminar(equipo: Equipo)
}
