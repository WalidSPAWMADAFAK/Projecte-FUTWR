package com.example.futwr.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.futwr.Noticia

class NoticiaViewModel : ViewModel() {

    private val listaCompleta = mutableListOf<Noticia>()
    private val _noticiasFiltradas = MutableLiveData<List<Noticia>>(emptyList())
    val noticiasFiltradas: LiveData<List<Noticia>> = _noticiasFiltradas

    private var categoriaActual: String? = null

    fun cargarNoticiasIniciales(noticias: List<Noticia>) {
        if (listaCompleta.isEmpty()) {
            listaCompleta.addAll(noticias)
            aplicarFiltro(categoriaActual)
        }
    }

    fun aplicarFiltro(categoria: String?) {
        categoriaActual = categoria
        val resultado = if (categoria == null) {
            listaCompleta.toList()
        } else {
            listaCompleta.filter { it.categoria.equals(categoria, ignoreCase = true) }
        }
        _noticiasFiltradas.value = resultado
    }
}