package com.example.futwr.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.futwr.Noticia

class NoticiaViewModel : ViewModel() {

    private val listaCompleta = mutableListOf<Noticia>()

    private val _noticiasFiltradas = MutableLiveData<List<Noticia>>()
    val noticiasFiltradas: LiveData<List<Noticia>> = _noticiasFiltradas

    private var categoriaActual: String? = null
    private var textoBusquedaActual: String = ""

    fun cargarNoticiasIniciales(noticias: List<Noticia>) {
        if (listaCompleta.isEmpty()) {
            listaCompleta.addAll(noticias)
            aplicarFiltrosInternos()
        }
    }

    fun aplicarFiltro(categoria: String?) {
        categoriaActual = categoria
        aplicarFiltrosInternos()
    }

    fun filtrarPorTexto(texto: String) {
        textoBusquedaActual = texto.trim()
        aplicarFiltrosInternos()
    }

    fun agregarNoticia(noticia: Noticia) {
        listaCompleta.add(0, noticia)
        aplicarFiltrosInternos()
    }

    fun modificarNoticia(
        noticiaOriginal: Noticia,
        nuevoTitulo: String,
        nuevoCuerpo: String,
        nuevaCategoria: String
    ) {
        val index = listaCompleta.indexOf(noticiaOriginal)
        if (index != -1) {
            listaCompleta[index] = noticiaOriginal.copy(
                titulo = nuevoTitulo,
                cuerpo = nuevoCuerpo,
                categoria = nuevaCategoria
            )
            aplicarFiltrosInternos()
        }
    }

    fun eliminarNoticia(noticia: Noticia) {
        listaCompleta.remove(noticia)
        aplicarFiltrosInternos()
    }

    private fun aplicarFiltrosInternos() {
        val resultado = listaCompleta.filter { noticia ->
            val coincideCategoria = categoriaActual.isNullOrBlank() ||
                    noticia.categoria.equals(categoriaActual, ignoreCase = true)

            val coincideTexto = textoBusquedaActual.isEmpty() ||
                    noticia.titulo.contains(textoBusquedaActual, ignoreCase = true) ||
                    noticia.cuerpo.contains(textoBusquedaActual, ignoreCase = true) ||
                    noticia.categoria.contains(textoBusquedaActual, ignoreCase = true)

            coincideCategoria && coincideTexto
        }
        _noticiasFiltradas.value = resultado
    }
}