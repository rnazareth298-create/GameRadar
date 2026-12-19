package com.pmdm.gameradar.data

import com.pmdm.gameradar.domain.Juego

class JuegosRepository(private val api: ApiService) {

    suspend fun getJuegos(categoria: String? = null): List<Juego> =

        api.obtenerJuegos(categoria = categoria).map { it.toDomain() }

}