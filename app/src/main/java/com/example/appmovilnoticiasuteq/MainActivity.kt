package com.example.appmovilnoticiasuteq

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.appmovilnoticiasuteq.adapters.NoticiaAdapter
import com.example.appmovilnoticiasuteq.adapters.RevistaAdapter
import com.example.appmovilnoticiasuteq.adapters.VideoAdapter
import com.example.appmovilnoticiasuteq.data.Noticia
import com.example.appmovilnoticiasuteq.data.Revista
import com.example.appmovilnoticiasuteq.data.UteqRepositorio
import com.example.appmovilnoticiasuteq.data.VideoYoutube
import com.example.appmovilnoticiasuteq.util.abrirEnlace
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private enum class Seccion { NOTICIAS, VIDEOS, REVISTAS }

    private lateinit var listView: ListView
    private lateinit var swipe: SwipeRefreshLayout
    private lateinit var estado: LinearLayout
    private lateinit var txtEstadoTitulo: TextView
    private lateinit var txtEstadoDetalle: TextView
    private lateinit var btnReintentar: View
    private lateinit var txtTitulo: TextView
    private lateinit var txtSubtitulo: TextView
    private lateinit var imgLogoUteq: ImageView
    private lateinit var imgEscudo: ImageView
    private lateinit var imgLogoYoutube: ImageView
    private lateinit var tabs: Map<Seccion, View>

    private var seccionActual = Seccion.NOTICIAS
    private var carga: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        // Barra de estado verde con íconos claros y barra de navegación clara
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val encabezado = findViewById<View>(R.id.encabezado)
        val navInferior = findViewById<View>(R.id.navInferior)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.raiz)) { _, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            encabezado.setPadding(barras.left, barras.top, barras.right, 0)
            navInferior.setPadding(barras.left, 0, barras.right, barras.bottom)
            insets
        }

        listView = findViewById(R.id.listView)
        swipe = findViewById(R.id.swipe)
        estado = findViewById(R.id.estado)
        txtEstadoTitulo = findViewById(R.id.txtEstadoTitulo)
        txtEstadoDetalle = findViewById(R.id.txtEstadoDetalle)
        btnReintentar = findViewById(R.id.btnReintentar)
        txtTitulo = findViewById(R.id.txtTituloSeccion)
        txtSubtitulo = findViewById(R.id.txtSubtituloSeccion)
        imgLogoUteq = findViewById(R.id.imgLogoUteq)
        imgEscudo = findViewById(R.id.imgEscudo)
        imgLogoYoutube = findViewById(R.id.imgLogoYoutube)

        // Pie de página dentro de la lista
        listView.addFooterView(
            LayoutInflater.from(this).inflate(R.layout.footer_lista, listView, false), null, false
        )
        // Tocar cualquier parte de la tarjeta también abre el enlace
        listView.setOnItemClickListener { parent, _, position, _ ->
            when (val item = parent.getItemAtPosition(position)) {
                is Noticia -> abrirEnlace(this, item.url)
                is VideoYoutube -> abrirEnlace(this, item.url)
                is Revista -> abrirEnlace(this, item.url)
            }
        }

        swipe.setColorSchemeColors(
            ContextCompat.getColor(this, R.color.uteq_verde),
            ContextCompat.getColor(this, R.color.uteq_amarillo)
        )
        swipe.setOnRefreshListener { cargar(seccionActual) }
        btnReintentar.setOnClickListener { cargar(seccionActual) }

        tabs = mapOf(
            Seccion.NOTICIAS to findViewById(R.id.tabNoticias),
            Seccion.VIDEOS to findViewById(R.id.tabVideos),
            Seccion.REVISTAS to findViewById(R.id.tabRevistas)
        )
        tabs.forEach { (seccion, tab) ->
            tab.setOnClickListener {
                if (seccion == seccionActual) listView.smoothScrollToPosition(0) else mostrar(seccion)
            }
        }

        mostrar(Seccion.NOTICIAS)
    }

    private fun mostrar(seccion: Seccion) {
        seccionActual = seccion
        tabs.forEach { (s, tab) -> tab.isSelected = s == seccion }

        // Encabezado: logo UTEQ para noticias; escudo + YouTube UTEQ para videos y revistas
        val esNoticias = seccion == Seccion.NOTICIAS
        imgLogoUteq.visibility = if (esNoticias) View.VISIBLE else View.GONE
        imgEscudo.visibility = if (esNoticias) View.GONE else View.VISIBLE
        imgLogoYoutube.visibility = if (esNoticias) View.GONE else View.VISIBLE
        val (titulo, subtitulo) = when (seccion) {
            Seccion.NOTICIAS -> R.string.titulo_noticias to R.string.sub_noticias
            Seccion.VIDEOS -> R.string.titulo_videos to R.string.sub_videos
            Seccion.REVISTAS -> R.string.titulo_revistas to R.string.sub_revistas
        }
        txtTitulo.setText(titulo)
        txtSubtitulo.setText(subtitulo)

        listView.adapter = null
        cargar(seccion)
    }

    private fun cargar(seccion: Seccion) {
        carga?.cancel()
        estado.visibility = View.GONE
        swipe.isRefreshing = true

        carga = lifecycleScope.launch {
            try {
                val adapter = when (seccion) {
                    Seccion.NOTICIAS -> NoticiaAdapter(this@MainActivity, UteqRepositorio.obtenerNoticias())
                    Seccion.VIDEOS -> VideoAdapter(this@MainActivity, UteqRepositorio.obtenerVideos())
                    Seccion.REVISTAS -> RevistaAdapter(this@MainActivity, UteqRepositorio.obtenerRevistas())
                }
                listView.adapter = adapter
                listView.scheduleLayoutAnimation()
                swipe.isRefreshing = false
                if (adapter.isEmpty) mostrarEstado(getString(R.string.sin_registros), "", false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                swipe.isRefreshing = false
                mostrarEstado(
                    getString(R.string.error_titulo),
                    e.message ?: e.javaClass.simpleName,
                    true
                )
            }
        }
    }

    private fun mostrarEstado(titulo: String, detalle: String, conReintento: Boolean) {
        txtEstadoTitulo.text = titulo
        txtEstadoDetalle.text = detalle
        txtEstadoDetalle.visibility = if (detalle.isBlank()) View.GONE else View.VISIBLE
        btnReintentar.visibility = if (conReintento) View.VISIBLE else View.GONE
        estado.visibility = View.VISIBLE
    }
}
