package com.example.appvoltio

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.appvoltio.data.AppDatabase
import com.example.appvoltio.data.EquipoDao
import com.example.appvoltio.model.Equipo
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EquipoDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: EquipoDao

    @Before
    fun crearBase() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        dao = db.equipoDao()
    }

    @After
    fun cerrarBase() {
        db.close()
    }

    @Test
    fun guardaYLeeUnEquipo() = runBlocking {
        dao.upsert(Equipo(id = 1, codigo = "TR-001", tipo = "Transformador", ubicacion = "Subestación Norte"))

        val equipos = dao.observarTodos().first()

        assertEquals(1, equipos.size)
        assertEquals("TR-001", equipos[0].codigo)
    }

    @Test
    fun upsertActualizaElEquipoSinDuplicarlo() = runBlocking {
        dao.upsert(Equipo(id = 1, codigo = "TR-001", tipo = "Transformador", ubicacion = "Subestación Norte"))
        dao.upsert(Equipo(id = 1, codigo = "TR-001", tipo = "Transformador", ubicacion = "Planta Quilicura"))

        val equipos = dao.observarTodos().first()

        assertEquals(1, equipos.size)
        assertEquals("Planta Quilicura", equipos[0].ubicacion)
    }

    @Test
    fun eliminarFueraDeConservaSoloLosIndicados() = runBlocking {
        dao.upsertTodos(
            listOf(
                Equipo(id = 1, codigo = "TR-001", tipo = "Transformador", ubicacion = "Norte"),
                Equipo(id = 2, codigo = "RL-014", tipo = "Relé de protección", ubicacion = "Quilicura")
            )
        )

        dao.eliminarFueraDe(listOf(2))

        val equipos = dao.observarTodos().first()
        assertEquals(1, equipos.size)
        assertEquals("RL-014", equipos[0].codigo)
    }
}
