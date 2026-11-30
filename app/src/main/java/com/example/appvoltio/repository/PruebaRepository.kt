package com.example.appvoltio.repository

import com.example.appvoltio.data.PruebaDao
import com.example.appvoltio.data.remote.EquiposApi
import com.example.appvoltio.data.remote.aDto
import com.example.appvoltio.data.remote.aEntidad
import com.example.appvoltio.model.Prueba
import kotlinx.coroutines.flow.Flow

class PruebaRepository(
    private val pruebaDao: PruebaDao,
    private val api: EquiposApi
) {

    fun pruebasDeEquipo(equipoId: Int): Flow<List<Prueba>> =
        pruebaDao.observarPorEquipo(equipoId)

    suspend fun obtenerPorId(id: Int): Prueba? = pruebaDao.obtenerPorId(id)

    suspend fun refrescarDeEquipo(equipoId: Int): Resultado<Unit> = llamadaSegura {
        val remotas = api.listarPruebas(equipoId).map { it.aEntidad() }
        if (remotas.isEmpty()) {
            pruebaDao.eliminarDeEquipo(equipoId)
        } else {
            pruebaDao.upsertTodos(remotas)
            pruebaDao.eliminarDeEquipoFueraDe(equipoId, remotas.map { it.id })
        }
    }

    suspend fun guardar(prueba: Prueba): Resultado<Prueba> = llamadaSegura {
        val creada = api.crearPrueba(prueba.equipoId, prueba.aDto()).aEntidad()
        pruebaDao.upsert(creada)
        creada
    }

    suspend fun actualizar(prueba: Prueba): Resultado<Prueba> = llamadaSegura {
        val actualizada = api.actualizarPrueba(prueba.id, prueba.aDto()).aEntidad()
        pruebaDao.upsert(actualizada)
        actualizada
    }

    suspend fun eliminar(prueba: Prueba): Resultado<Unit> = llamadaSegura {
        api.eliminarPrueba(prueba.id)
        pruebaDao.eliminar(prueba)
    }
}
