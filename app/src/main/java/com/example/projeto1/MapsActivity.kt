package com.example.projeto1

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.projeto1.database.DatabaseHandler
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class MapsActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap
    private var zoom = 15f
    private var tipoMapa = "ROADMAP"
    private var filtroId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_maps)

        // Lê as configurações salvas
        val prefs = getSharedPreferences("com.example.projeto1_preferences", Context.MODE_PRIVATE)
        zoom = prefs.getString("zoom_padrao", "15")?.toFloat() ?: 15f
        tipoMapa = prefs.getString("tipo_mapa", "ROADMAP") ?: "ROADMAP"

        // Verifica se veio com ID específico para filtrar
        filtroId = intent.getIntExtra("_id", -1)

        // Inicializa o mapa
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        findViewById<Button>(R.id.btVerPontos).setOnClickListener {
            carregarPontos()
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        // Aplica o tipo de mapa das configurações
        mMap.mapType = when (tipoMapa) {
            "SATELLITE" -> GoogleMap.MAP_TYPE_SATELLITE
            "HYBRID"    -> GoogleMap.MAP_TYPE_HYBRID
            "TERRAIN"   -> GoogleMap.MAP_TYPE_TERRAIN
            else        -> GoogleMap.MAP_TYPE_NORMAL
        }

        // Se veio com filtro de ID, já carrega direto
        if (filtroId > -1) {
            findViewById<Button>(R.id.btVerPontos).visibility = View.GONE
            carregarPontos()
            return
        }

        // Centraliza no ponto atual se tiver localização
        val latitude = intent.getDoubleExtra("latitude", Double.NaN)
        val longitude = intent.getDoubleExtra("longitude", Double.NaN)
        if (!latitude.isNaN() && !longitude.isNaN()) {
            val posicaoAtual = LatLng(latitude, longitude)
            mMap.addMarker(MarkerOptions().position(posicaoAtual).title("Minha Localização"))
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(posicaoAtual, zoom))
        }
    }

    private fun carregarPontos() {
        findViewById<Button>(R.id.btVerPontos).visibility = View.GONE

        val db = DatabaseHandler(this)
        var pontos = db.listar()
        db.close()

        // Filtra por ID se necessário
        if (filtroId > -1) pontos = pontos.filter { it._id == filtroId }

        if (pontos.isEmpty()) {
            AlertDialog.Builder(this)
                .setTitle("Sem pontos")
                .setMessage("Nenhum ponto turístico cadastrado ainda.")
                .setNeutralButton("OK", null)
                .show()
            return
        }

        pontos.forEach { ponto ->
            val posicao = LatLng(ponto.latitude, ponto.longitude)
            mMap.addMarker(
                MarkerOptions()
                    .position(posicao)
                    .title(ponto.nome)
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE))
            )
        }

        val primeiro = LatLng(pontos.first().latitude, pontos.first().longitude)
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(primeiro, zoom))
    }
}