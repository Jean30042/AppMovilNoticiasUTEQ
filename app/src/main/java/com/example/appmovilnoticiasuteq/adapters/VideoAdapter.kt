package com.example.appmovilnoticiasuteq.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.appmovilnoticiasuteq.R
import com.example.appmovilnoticiasuteq.data.VideoYoutube
import com.example.appmovilnoticiasuteq.util.abrirEnlace
import com.example.appmovilnoticiasuteq.util.fechaLarga

class VideoAdapter(
    private val context: Context,
    private val videos: List<VideoYoutube>
) : BaseAdapter() {

    private class ViewHolder(v: View) {
        val tarjeta: View = v.findViewById<View>(R.id.tarjeta).apply { clipToOutline = true }
        val contenedorPortada: View = v.findViewById(R.id.contenedorPortada)
        val portada: ImageView = v.findViewById(R.id.imgPortada)
        val titulo: TextView = v.findViewById(R.id.txtTitulo)
        val fecha: TextView = v.findViewById(R.id.txtFecha)
        val enlace: TextView = v.findViewById(R.id.txtEnlace)
        val btnEnlace: View = v.findViewById(R.id.btnEnlace)
    }

    override fun getCount() = videos.size
    override fun getItem(position: Int) = videos[position]
    override fun getItemId(position: Int) = videos[position].id

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val vista = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_video, parent, false).also { it.tag = ViewHolder(it) }
        val h = vista.tag as ViewHolder
        val v = videos[position]

        h.titulo.text = v.titulo?.trim().orEmpty()
        h.fecha.text = context.getString(R.string.publicado_el, fechaLarga(v.fechaPublicacion))
        h.enlace.text = v.url.orEmpty()
        // El enlace y la portada abren el video en YouTube o en el navegador
        h.btnEnlace.setOnClickListener { abrirEnlace(context, v.url) }
        h.contenedorPortada.setOnClickListener { abrirEnlace(context, v.url) }

        Glide.with(context)
            .load(v.imagen)
            .placeholder(R.drawable.placeholder_imagen)
            .error(R.drawable.placeholder_imagen)
            .centerCrop()
            .transition(DrawableTransitionOptions.withCrossFade())
            .into(h.portada)

        return vista
    }
}
