package com.example.appmovilnoticiasuteq.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.appmovilnoticiasuteq.R
import com.example.appmovilnoticiasuteq.data.Revista
import com.example.appmovilnoticiasuteq.util.abrirEnlace
import com.example.appmovilnoticiasuteq.util.dp
import com.example.appmovilnoticiasuteq.util.nombreMes

class RevistaAdapter(
    private val context: Context,
    private val revistas: List<Revista>
) : BaseAdapter() {

    private val radio = context.dp(10)

    private class ViewHolder(v: View) {
        val portada: ImageView = v.findViewById(R.id.imgPortada)
        val mesChip: TextView = v.findViewById(R.id.txtMesChip)
        val titulo: TextView = v.findViewById(R.id.txtTitulo)
        val anioMes: TextView = v.findViewById(R.id.txtAnioMes)
        val enlace: TextView = v.findViewById(R.id.txtEnlace)
        val btnEnlace: View = v.findViewById(R.id.btnEnlace)
    }

    override fun getCount() = revistas.size
    override fun getItem(position: Int) = revistas[position]
    override fun getItemId(position: Int) = revistas[position].id

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val vista = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_revista, parent, false).also { it.tag = ViewHolder(it) }
        val h = vista.tag as ViewHolder
        val r = revistas[position]

        h.mesChip.text = "${nombreMes(r.mes)} ${r.anio ?: ""}".trim()
        h.titulo.text = r.titulo.orEmpty()
        h.anioMes.text = context.getString(R.string.anio_mes, r.anio ?: 0, r.mes ?: 0)
        h.enlace.text = r.url.orEmpty()
        h.btnEnlace.setOnClickListener { abrirEnlace(context, r.url) }

        Glide.with(context)
            .load(r.imagen)
            .placeholder(R.drawable.placeholder_imagen)
            .error(R.drawable.placeholder_imagen)
            .transform(CenterCrop(), RoundedCorners(radio))
            .transition(DrawableTransitionOptions.withCrossFade())
            .into(h.portada)

        return vista
    }
}
