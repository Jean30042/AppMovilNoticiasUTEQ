package com.example.appmovilnoticiasuteq.adapters

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.appmovilnoticiasuteq.R
import com.example.appmovilnoticiasuteq.data.Noticia
import com.example.appmovilnoticiasuteq.util.abrirEnlace
import com.example.appmovilnoticiasuteq.util.esColorClaro
import com.example.appmovilnoticiasuteq.util.fechaLarga

class NoticiaAdapter(
    private val context: Context,
    private val noticias: List<Noticia>
) : BaseAdapter() {

    private class ViewHolder(v: View) {
        val tarjeta: View = v.findViewById<View>(R.id.tarjeta).apply { clipToOutline = true }
        val categoria: TextView = v.findViewById(R.id.txtCategoria)
        val titular: TextView = v.findViewById(R.id.txtTitular)
        val portada: ImageView = v.findViewById(R.id.imgPortada)
        val fecha: TextView = v.findViewById(R.id.txtFecha)
        val enlace: TextView = v.findViewById(R.id.txtEnlace)
        val btnEnlace: View = v.findViewById(R.id.btnEnlace)
    }

    override fun getCount() = noticias.size
    override fun getItem(position: Int) = noticias[position]
    override fun getItemId(position: Int) = noticias[position].id

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val vista = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_noticia, parent, false).also { it.tag = ViewHolder(it) }
        val h = vista.tag as ViewHolder
        val n = noticias[position]

        // Categoría con el color que trae la API (datos_api -> gtColorIdentf)
        val color = colorCategoria(n.color)
        h.categoria.text = n.categoria.orEmpty()
        h.categoria.visibility = if (n.categoria.isNullOrBlank()) View.GONE else View.VISIBLE
        h.categoria.backgroundTintList = ColorStateList.valueOf(color)
        h.categoria.setTextColor(
            ContextCompat.getColor(context, if (esColorClaro(color)) R.color.texto_titulo else R.color.white)
        )

        h.titular.text = n.titulo?.trim().orEmpty()
        h.fecha.text = context.getString(R.string.publicada_el, fechaLarga(n.fechaPublicacion))
        h.enlace.text = n.url.orEmpty()
        h.btnEnlace.setOnClickListener { abrirEnlace(context, n.url) }

        Glide.with(context)
            .load(n.imagen)
            .placeholder(R.drawable.placeholder_imagen)
            .error(R.drawable.placeholder_imagen)
            .centerCrop()
            .transition(DrawableTransitionOptions.withCrossFade())
            .into(h.portada)

        return vista
    }

    private fun colorCategoria(hex: String?): Int = try {
        if (hex.isNullOrBlank()) ContextCompat.getColor(context, R.color.uteq_verde)
        else Color.parseColor(hex.trim())
    } catch (e: IllegalArgumentException) {
        ContextCompat.getColor(context, R.color.uteq_verde)
    }
}
