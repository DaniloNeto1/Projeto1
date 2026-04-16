package com.example.projeto1

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.projeto1.database.DatabaseHandler
import com.example.projeto1.entity.Localizacao
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity(), LocationListener {

    companion object {
        const val API_KEY_GEO = "AIzaSyAn0Nrw24K7gtT7M5ECCm_x0mYi_Ny_luU"
    }
    private lateinit var locationManager: LocationManager
    private var latitude = 0.0
    private var longitude = 0.0

    private val CAMERA_REQUEST_CODE = 2
    private val LOCATION_PERMISSION_REQUEST_CODE = 1
    private lateinit var photoUri: Uri

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicializa o GPS
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager

        // Pede permissão de localização
        ActivityCompat.requestPermissions(
            this,
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ),
            LOCATION_PERMISSION_REQUEST_CODE
        )

        // Se já tem permissão, começa a ouvir o GPS
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED) {
            locationManager.requestLocationUpdates(
                LocationManager.NETWORK_PROVIDER, 0, 0f, this
            )
        }

        // Configura os botões
        findViewById<Button>(R.id.btCamera).setOnClickListener { abrirCamera() }
        findViewById<Button>(R.id.btGaleria).setOnClickListener {
            startActivity(Intent(this, GaleriaActivity::class.java))
        }
        findViewById<Button>(R.id.btMapa).setOnClickListener {
            val intent = Intent(this, MapsActivity::class.java)
            intent.putExtra("latitude", latitude)
            intent.putExtra("longitude", longitude)
            startActivity(intent)
        }
        findViewById<Button>(R.id.btConfiguracoes).setOnClickListener {
            startActivity(Intent(this, ConfiguracoesActivity::class.java))
        }
    }

    // Chamado quando o GPS atualiza a posição
    override fun onLocationChanged(location: Location) {
        latitude = location.latitude
        longitude = location.longitude
        locationManager.removeUpdates(this)
    }

    // Abre a câmera
    private fun abrirCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        photoUri = criarUriImagem()
        intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
        startActivityForResult(intent, CAMERA_REQUEST_CODE)
    }

    // Cria um URI para salvar a foto
    private fun criarUriImagem(): Uri {
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "ponto_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        }
        return contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)!!
    }

    private fun obterEndereco(lat: Double, lng: Double, callback: (String) -> Unit) {
        if (lat == 0.0 && lng == 0.0) {
            callback("Localização não disponível")
            return
        }
        Thread {
            try {
                val url = "https://maps.googleapis.com/maps/api/geocode/json?latlng=$lat,$lng&key=$API_KEY_GEO"
                val resposta = java.net.URL(url).readText()
                val json = org.json.JSONObject(resposta)
                val resultados = json.getJSONArray("results")
                val endereco = if (resultados.length() > 0) {
                    resultados.getJSONObject(0).getString("formatted_address")
                } else {
                    "Endereço não encontrado"
                }
                runOnUiThread { callback(endereco) }
            } catch (e: Exception) {
                runOnUiThread { callback("Erro ao buscar endereço") }
            }
        }.start()
    }

    // Chamado quando a câmera retorna com a foto
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == CAMERA_REQUEST_CODE && resultCode == RESULT_OK) {

            // Mostra um loading enquanto busca o endereço
            val loading = android.app.ProgressDialog(this).apply {
                setMessage("Buscando endereço...")
                setCancelable(false)
                show()
            }

            obterEndereco(latitude, longitude) { endereco ->
                loading.dismiss()
                val localizacao = Localizacao(
                    _id = 0,
                    longitude = longitude,
                    latitude = latitude,
                    nome = endereco,
                    descricao = "",
                    dataAdd = SimpleDateFormat(
                        "dd/MM/yyyy HH:mm:ss",
                        Locale.getDefault()
                    ).format(Date()),
                    imageUri = photoUri.toString()
                )
                val db = DatabaseHandler(this)
                db.inserir(localizacao)
                db.close()
                Toast.makeText(
                    this,
                    "Ponto salvo!\nEndereço: $endereco",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}