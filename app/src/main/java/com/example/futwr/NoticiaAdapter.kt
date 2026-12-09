package com.example.futwr

import android.app.AlertDialog
import android.content.Context
import android.text.InputType
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView

class NoticiaAdapter(
    private val listaNoticias: MutableList<Noticia>,
    private val onComentarClick: (Noticia) -> Unit,
    private val onModificarNoticia: (
        noticiaOriginal: Noticia,
        nuevoTitulo: String,
        nuevoCuerpo: String,
        nuevaCategoria: String
    ) -> Unit = { _, _, _, _ -> },
    private val onEliminarNoticia: (noticia: Noticia) -> Unit = {}
) : RecyclerView.Adapter<NoticiaAdapter.NoticiaViewHolder>() {

    class NoticiaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitulo: TextView = itemView.findViewById(R.id.tvTituloNoticia)
        val tvCuerpo: TextView = itemView.findViewById(R.id.tvCuerpoNoticia)
        val tvComentarios: TextView = itemView.findViewById(R.id.tvComentariosInfo)
        val imgNoticia: ImageView = itemView.findViewById(R.id.imgNoticia)
        val btnComentarItem: TextView = itemView.findViewById(R.id.btnComentar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoticiaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_noticia, parent, false)
        return NoticiaViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoticiaViewHolder, position: Int) {
        val noticia = listaNoticias[position]
        holder.tvTitulo.text = noticia.titulo
        holder.tvCuerpo.text = noticia.cuerpo
        holder.tvComentarios.text = noticia.comentarios
        holder.imgNoticia.setImageResource(noticia.imagenResId)

        holder.imgNoticia.contentDescription = "Imagen de la noticia: ${noticia.titulo}"
        holder.btnComentarItem.contentDescription = "Abrir comentarios de ${noticia.titulo}"

        holder.btnComentarItem.setOnClickListener {
            onComentarClick(noticia)
        }

        holder.itemView.setOnLongClickListener {
            val context = holder.itemView.context
            val opciones = arrayOf("Modificar noticia", "Eliminar noticia")

            AlertDialog.Builder(context)
                .setTitle("Gestión de Noticia")
                .setItems(opciones) { _, which ->
                    val posActual = holder.adapterPosition
                    if (posActual != RecyclerView.NO_POSITION) {
                        val noticiaActual = listaNoticias[posActual]
                        when (which) {
                            0 -> mostrarDialogoModificar(context, noticiaActual, posActual)
                            1 -> eliminarNoticia(context, noticiaActual)
                        }
                    }
                }
                .show()
            true
        }
    }

    override fun getItemCount(): Int {
        return listaNoticias.size
    }

    fun agregarNoticia(noticia: Noticia) {
        listaNoticias.add(0, noticia)
        notifyItemInserted(0)
        Log.d("FUTWR_EVENT", "Noticia añadida con éxito: ${noticia.titulo}")
    }

    fun actualizarLista(nuevasNoticias: List<Noticia>) {
        listaNoticias.clear()
        listaNoticias.addAll(nuevasNoticias)
        notifyDataSetChanged()
    }

    private fun mostrarDialogoModificar(context: Context, noticia: Noticia, position: Int) {
        val categorias = arrayOf(
            "Jugadores",
            "Laliga",
            "Serie A",
            "Premier League",
            "Champions League"
        )

        val contenedor = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }

        val etTitulo = EditText(context).apply {
            hint = "Título de la noticia"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            setText(noticia.titulo)
        }

        val etCuerpo = EditText(context).apply {
            hint = "Descripción o cuerpo de la noticia"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            setText(noticia.cuerpo)
        }

        val spinnerCategoria = Spinner(context).apply {
            adapter = ArrayAdapter(
                context,
                android.R.layout.simple_spinner_dropdown_item,
                categorias
            )
            val indiceCat = categorias.indexOfFirst {
                it.equals(noticia.categoria, ignoreCase = true)
            }
            if (indiceCat >= 0) {
                setSelection(indiceCat)
            }
        }

        contenedor.addView(etTitulo)
        contenedor.addView(etCuerpo)
        contenedor.addView(spinnerCategoria)

        AlertDialog.Builder(context)
            .setTitle("Modificar noticia")
            .setView(contenedor)
            .setPositiveButton("Guardar") { _, _ ->
                val nuevoTitulo = etTitulo.text.toString().trim()
                val nuevoCuerpo = etCuerpo.text.toString().trim()
                val nuevaCategoria = spinnerCategoria.selectedItem.toString()

                if (nuevoTitulo.isNotBlank() && nuevoCuerpo.isNotBlank()) {
                    onModificarNoticia(noticia, nuevoTitulo, nuevoCuerpo, nuevaCategoria)
                    Toast.makeText(context, "Noticia modificada correctamente", Toast.LENGTH_SHORT).show()
                    Log.d("FUTWR_EVENT", "Noticia modificada en posición $position: $nuevoTitulo")
                } else {
                    Toast.makeText(context, "Completa el título y la descripción", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun eliminarNoticia(context: Context, noticia: Noticia) {
        onEliminarNoticia(noticia)
        Toast.makeText(context, "Noticia eliminada", Toast.LENGTH_SHORT).show()
        Log.d("FUTWR_EVENT", "Noticia eliminada: ${noticia.titulo}")
    }
}