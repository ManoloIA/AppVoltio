package com.example.appvoltio.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.appvoltio.data.Dependencias

class ResumenViewModelFactory(
    private val app: Application,
    private val equipoId: Int,
    private val pruebaId: Int
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        ResumenViewModel(
            equipoId,
            pruebaId,
            Dependencias.equipoRepository(app),
            Dependencias.pruebaRepository(app),
            Dependencias.climaRepository()
        ) as T
}
