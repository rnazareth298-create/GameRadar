package com.pmdm.gameradar.data

import com.pmdm.gameradar.domain.Juego

fun JuegoDto.toDomain(): Juego = Juego(

    id = id,

    titulo = title.trim(),

    imagenUrl = thumbnail,

    resumen = shortDescription.trim(),

    genero = genre,

    plataforma = platform,

    anio = releaseDate.take(4).toIntOrNull()

)