package com.example.futwr

data class Noticia(
    var titulo: String,
    var cuerpo: String,
    val comentarios: String,
    val imagenResId: Int,
    val categoria: String = "Partits"
)