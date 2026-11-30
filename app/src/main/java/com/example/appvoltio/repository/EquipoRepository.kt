package com.example.appvoltio.repository

import com.example.appvoltio.data.EquipoDao
import com.example.appvoltio.data.remote.EquiposApi
import com.example.appvoltio.data.remote.aDto
import com.example.appvoltio.data.remote.aEntidad
import com.example.appvoltio.model.Equipo
import kotlinx.coroutines.flow.Flow

/**
 * Los equipos viven en el microservicio (fuente de verdad) y Room guarda una copia local
 * que alimenta la interfaz. Cada operación se envía primero al servidor y, si resulta bien,
 * se refleja en Room.
 */
class EquipoRepository(
    private val equipoDao: EquipoDao,
    private val api: EquiposApi
) {

    fun observarTodos(): Flow<List<Equipo>> = equipoDao.observarTodos()

    fun equipoPorId(id: Int): Flow<Equipo?> = equipoDao.observarPorId(id)

    suspend fun refrescar(): Resultado<Unit> = llamadaSegura {
        val remotos = api.listarEquipos().map { it.aEntidad() }
        if (remotos.isEmpty()) {
            equipoDao.eliminarTodos()
        } else {
            equipoDao.upsertTodos(remotos)
            equipoDao.eliminarFueraDe(remotos.map { it.id })
        }
    }

    suspend fun guardar(equipo: Equipo): Resultado<Equipo> = llamadaSegura {
        val creado = api.crearEquipo(equipo.aDto()).aEntidad()
        equipoDao.upsert(creado)
        creado
    }

    suspend fun actualizar(equipo: Equipo): Resultado<Equipo> = llamadaSegura {
        val actualizado = api.actualizarEquipo(equipo.id, equipo.aDto()).aEntidad()
        equipoDao.upsert(actualizado)
        actualizado
    }

    suspend fun eliminar(equipo: Equipo): Resultado<Unit> = llamadaSegura {
        api.eliminarEquipo(equipo.id)
        equipoDao.eliminar(equipo)
    }
}
