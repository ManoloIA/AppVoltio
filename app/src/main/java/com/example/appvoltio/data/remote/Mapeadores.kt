package com.example.appvoltio.data.remote

import com.example.appvoltio.model.Equipo
import com.example.appvoltio.model.Prueba
import com.example.appvoltio.model.Usuario

fun EquipoDto.aEntidad(): Equipo = Equipo(
    id = id ?: 0,
    codigo = codigo.orEmpty(),
    tipo = tipo.orEmpty(),
    ubicacion = ubicacion.orEmpty(),
    fotoUri = fotoUri,
    latitud = latitud,
    longitud = longitud
)

fun Equipo.aDto(): EquipoDto = EquipoDto(
    id = if (id == 0) null else id,
    codigo = codigo,
    tipo = tipo,
    ubicacion = ubicacion,
    fotoUri = fotoUri,
    latitud = latitud,
    longitud = longitud
)

fun PruebaDto.aEntidad(): Prueba = Prueba(
    id = id ?: 0,
    equipoId = equipoId ?: 0,
    fecha = fecha.orEmpty(),
    hora = hora.orEmpty(),
    valorMedicion = valorMedicion ?: 0.0,
    unidad = unidad.orEmpty(),
    observaciones = observaciones.orEmpty()
)

fun Prueba.aDto(): PruebaDto = PruebaDto(
    id = if (id == 0) null else id,
    equipoId = equipoId,
    fecha = fecha,
    hora = hora,
    valorMedicion = valorMedicion,
    unidad = unidad,
    observaciones = observaciones
)

fun UsuarioDto.aModelo(): Usuario = Usuario(
    id = id ?: 0,
    usuario = usuario.orEmpty(),
    esAdmin = esAdmin ?: false
)
