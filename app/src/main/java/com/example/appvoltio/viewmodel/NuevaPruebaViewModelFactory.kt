package com.example.appvoltio.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.appvoltio.data.Dependencias

class NuevaPruebaViewModelFactory(
    private val app: Application,
    private val equipoId: Int,
    private val pruebaId: Int? = null
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        NuevaPruebaViewModel(equipoId, pruebaId, Dependencias.pruebaRepository(app)) as T
}
