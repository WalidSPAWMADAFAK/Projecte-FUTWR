package com.example.futwr

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.futwr.viewmodels.NoticiaViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var rvNoticias: RecyclerView
    private lateinit var noticiaAdapter: NoticiaAdapter
    private val noticiaViewModel: NoticiaViewModel by viewModels()

    private var idCategoriaSeleccionada = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rvNoticias = findViewById(R.id.rvNoticias)
        rvNoticias.layoutManager = LinearLayoutManager(this)

        noticiaAdapter = NoticiaAdapter(
            listaNoticias = mutableListOf(),
            onComentarClick = { _ ->
                val intent = Intent(this, ComentariosActivity::class.java)
                startActivity(intent)
            },
            onModificarNoticia = { noticiaOriginal, nuevoTitulo, nuevoCuerpo, nuevaCategoria ->
                noticiaViewModel.modificarNoticia(
                    noticiaOriginal = noticiaOriginal,
                    nuevoTitulo = nuevoTitulo,
                    nuevoCuerpo = nuevoCuerpo,
                    nuevaCategoria = nuevaCategoria
                )
            },
            onEliminarNoticia = { noticia ->
                noticiaViewModel.eliminarNoticia(noticia)
            }
        )
        rvNoticias.adapter = noticiaAdapter

        noticiaViewModel.noticiasFiltradas.observe(this) { noticias ->
            noticiaAdapter.actualizarLista(noticias)
        }

        val noticiasIniciales = listOf(
            Noticia(
                "AEK Atenas 2 - 3 Real Madrid",
                "El conjunto Madridista remonta al AEK de Atenas en Champions",
                "Comentarios (3)",
                R.drawable.madrid_atenas,
                "Champions League"
            ),
            Noticia(
                "FC Barcelona 2 - 1 Real Madrid",
                "El conjunto Merengue consigue arrebatarle los tres puntos al Barcelona en el Camp Nou",
                "Comentarios (5)",
                R.drawable.clasico,
                "Laliga"
            ),
            Noticia(
                "Harry Kane gana el Balón de Oro",
                "Harry Kane se lleva el Balón de Oro después de una gran temporada con el Bayern München e Inglaterra",
                "Comentarios (8)",
                R.drawable.kane,
                "Jugadores"
            ),
            Noticia(
                "Atalanta vs Inter en la Serie A",
                "Partidazo de máxima exigencia en Italia con mucho en juego en la Serie A",
                "Comentarios (4)",
                R.drawable.atalantainter,
                "Serie A"
            ),
            Noticia(
                "Jornada clave en la Premier League",
                "Los aspirantes al título en Inglaterra no dan tregua en una fecha decisiva de la Premier League",
                "Comentarios (6)",
                R.drawable.premier,
                "Premier League"
            )
        )
        noticiaViewModel.cargarNoticiasIniciales(noticiasIniciales)

        val btnBuscar = findViewById<ImageButton>(R.id.btnBuscar)
        val etBuscar = findViewById<EditText>(R.id.etBuscar)
        val ivLogo = findViewById<ImageView>(R.id.ivLogo)

        btnBuscar.contentDescription = "Buscar o mostrar campo de búsqueda de noticias"
        etBuscar.contentDescription = "Escribe para filtrar noticias por texto"
        ivLogo.contentDescription = "Logotipo FUTWR"

        btnBuscar.setOnClickListener {
            if (etBuscar.visibility == View.GONE) {
                etBuscar.visibility = View.VISIBLE
                ivLogo.visibility = View.GONE
                etBuscar.requestFocus()
                noticiaViewModel.filtrarPorTexto(etBuscar.text.toString())
            } else {
                etBuscar.visibility = View.GONE
                ivLogo.visibility = View.VISIBLE
                etBuscar.setText("")
                noticiaViewModel.filtrarPorTexto("")
            }
        }

        etBuscar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                noticiaViewModel.filtrarPorTexto(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        val btnPreferencias = findViewById<com.google.android.material.button.MaterialButton>(R.id.btnPreferencias)
        btnPreferencias.contentDescription = "Abrir preferencias de la aplicación"
        btnPreferencias.setOnClickListener {
            val intent = Intent(this, PreferenciasActivity::class.java)
            startActivity(intent)
        }

        val btnAyuda = findViewById<Button>(R.id.btnAyuda)
        btnAyuda?.contentDescription = "Abrir tutorial y ayuda"
        btnAyuda?.setOnClickListener {
            val intent = Intent(this, TutorialActivity::class.java)
            startActivity(intent)
        }

        val btnLogin = findViewById<ImageButton>(R.id.btnLogin)
        btnLogin?.contentDescription = "Abrir inicio de sesión"
        btnLogin?.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }

        val btnFiltros = findViewById<ImageButton>(R.id.btnFiltros)
        btnFiltros?.contentDescription = "Abrir menú de acciones y filtros"
        btnFiltros?.setOnClickListener { view ->
            val popup = PopupMenu(this, view)
            popup.menu.add(0, 1, 0, "Filtros de Noticias")
            popup.menu.add(0, 2, 1, "Añadir Noticia")
            popup.menu.add(0, 3, 2, "Mis Comentarios")
            popup.menu.add(0, 4, 3, "Iniciar Sesión / Registro")
            popup.menu.add(0, 5, 4, "Preferencias")
            popup.menu.add(0, 6, 5, "Tutorial / Ayuda")

            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    1 -> {
                        mostrarMenuCategorias(view)
                        true
                    }
                    2 -> {
                        mostrarDialogoNuevaNoticia()
                        true
                    }
                    3 -> {
                        startActivity(Intent(this, MisComentariosActivity::class.java))
                        true
                    }
                    4 -> {
                        startActivity(Intent(this, LoginActivity::class.java))
                        true
                    }
                    5 -> {
                        startActivity(Intent(this, PreferenciasActivity::class.java))
                        true
                    }
                    6 -> {
                        startActivity(Intent(this, TutorialActivity::class.java))
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }
    }

    private fun mostrarDialogoNuevaNoticia() {
        val categorias = arrayOf(
            "Jugadores",
            "Laliga",
            "Serie A",
            "Premier League",
            "Champions League"
        )

        val contenedor = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }

        val etTitulo = EditText(this).apply {
            hint = "Título de la noticia"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        }

        val etCuerpo = EditText(this).apply {
            hint = "Descripción de la noticia"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
        }

        val spinnerCategoria = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                categorias
            )
        }

        contenedor.addView(etTitulo)
        contenedor.addView(etCuerpo)
        contenedor.addView(spinnerCategoria)

        AlertDialog.Builder(this)
            .setTitle("Nueva noticia")
            .setView(contenedor)
            .setPositiveButton("Añadir") { _, _ ->
                val titulo = etTitulo.text.toString().trim()
                val cuerpo = etCuerpo.text.toString().trim()
                val categoria = spinnerCategoria.selectedItem.toString()

                if (titulo.isNotBlank() && cuerpo.isNotBlank()) {
                    val imagenRes = when (categoria) {
                        "Champions League" -> R.drawable.madrid_atenas
                        "Laliga" -> R.drawable.clasico
                        "Jugadores" -> R.drawable.kane
                        "Serie A" -> R.drawable.atalantainter
                        "Premier League" -> R.drawable.premier
                        else -> R.drawable.clasico
                    }

                    noticiaViewModel.agregarNoticia(
                        Noticia(
                            titulo = titulo,
                            cuerpo = cuerpo,
                            comentarios = "Comentarios (0)",
                            imagenResId = imagenRes,
                            categoria = categoria
                        )
                    )
                    Toast.makeText(this, "Noticia añadida", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Rellena el título y la descripción", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun mostrarMenuCategorias(anchorView: View) {
        val popupCategorias = PopupMenu(this, anchorView)
        val grupoCategorias = 99

        popupCategorias.menu.add(grupoCategorias, 100, 0, "Todas las noticias")
        popupCategorias.menu.add(grupoCategorias, 101, 1, "Jugadores")
        popupCategorias.menu.add(grupoCategorias, 102, 2, "Laliga")
        popupCategorias.menu.add(grupoCategorias, 103, 3, "Serie A")
        popupCategorias.menu.add(grupoCategorias, 104, 4, "Premier League")
        popupCategorias.menu.add(grupoCategorias, 105, 5, "Champions League")

        popupCategorias.menu.setGroupCheckable(grupoCategorias, true, true)
        popupCategorias.menu.findItem(idCategoriaSeleccionada)?.isChecked = true

        popupCategorias.setOnMenuItemClickListener { catItem ->
            val categoria = when (catItem.itemId) {
                100 -> null
                101 -> "Jugadores"
                102 -> "Laliga"
                103 -> "Serie A"
                104 -> "Premier League"
                105 -> "Champions League"
                else -> return@setOnMenuItemClickListener false
            }
            idCategoriaSeleccionada = catItem.itemId
            noticiaViewModel.aplicarFiltro(categoria)
            true
        }
        popupCategorias.show()
    }
}