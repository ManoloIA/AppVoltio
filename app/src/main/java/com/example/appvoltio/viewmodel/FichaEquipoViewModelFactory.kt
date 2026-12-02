package com.example.appvoltio.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.appvoltio.data.Dependencias

class FichaEquipoViewModelFactory(
    private val app: Application,
    private val equipoId: Int
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        FichaEquipoViewModel(
            equipoId,
            Dependencias.equipoRepository(app),
            Dependencias.pruebaRepository(app),
            Dependencias.climaRepository()
        ) as T
}
