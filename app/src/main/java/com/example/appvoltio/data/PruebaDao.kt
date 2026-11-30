package com.example.appvoltio.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.example.appvoltio.model.Prueba
import kotlinx.coroutines.flow.Flow

@Dao
interface PruebaDao {

    @Query("SELECT * FROM prueba WHERE equipoId = :equipoId ORDER BY fecha DESC, hora DESC, id DESC")
    fun observarPorEquipo(equipoId: Int): Flow<List<Prueba>>

    @Query("SELECT * FROM prueba WHERE id = :id")
    suspend fun obtenerPorId(id: Int): Prueba?

    @Upsert
    suspend fun upsert(prueba: Prueba)

    @Upsert
    suspend fun upsertTodos(pruebas: List<Prueba>)

    @Query("DELETE FROM prueba WHERE equipoId = :equipoId AND id NOT IN (:ids)")
    suspend fun eliminarDeEquipoFueraDe(equipoId: Int, ids: List<Int>)

    @Query("DELETE FROM prueba WHERE equipoId = :equipoId")
    suspend fun eliminarDeEquipo(equipoId: Int)

    @Delete
    suspend fun eliminar(prueba: Prueba)
}
