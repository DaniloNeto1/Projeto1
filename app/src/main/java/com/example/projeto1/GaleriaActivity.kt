package com.example.projeto1

import android.app.Dialog
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.projeto1.database.DatabaseHandler
import com.example.projeto1.entity.Localizacao

class GaleriaActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHandler
    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_galeria)

        db = DatabaseHandler(this)
        recyclerView = findViewById(R.id.rvGaleria)
        recyclerView.layoutManager = GridLayoutManager(this, 3)

        carregarLista()
    }

    private fun carregarLista() {
        val pontos = db.listar()
        recyclerView.adapter = GaleriaAdapter(pontos,
            onClickDetalhe = { ponto -> mostrarDetalhe(ponto) },
            onClickDeletar = { ponto -> confirmarDelete(ponto) }
        )
    }

    private fun confirmarDelete(ponto: Localizacao) {
        AlertDialog.Builder(this)
            .setTitle("Excluir ponto")
            .setMessage("Deseja excluir '${ponto.nome}'?")
            .setPositiveButton("Sim") { _, _ ->
                db.deletar(ponto._id)
                carregarLista()
                Toast.makeText(this, "Ponto excluído!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Não", null)
            .show()
    }

    private fun mostrarDetalhe(ponto: Localizacao) {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_detalhe)

        dialog.findViewById<ImageView>(R.id.ivFoto).setImageURI(Uri.parse(ponto.imageUri))
        dialog.findViewById<TextView>(R.id.tvNome).text = ponto.nome
        dialog.findViewById<TextView>(R.id.tvDescricao).text = ponto.descricao
        dialog.findViewById<TextView>(R.id.tvData).text = ponto.dataAdd

        dialog.findViewById<Button>(R.id.btnEditar).setOnClickListener {
            dialog.dismiss()
            mostrarEdicao(ponto)
        }
        dialog.findViewById<Button>(R.id.btnDeletar).setOnClickListener {
            dialog.dismiss()
            confirmarDelete(ponto)
        }

        dialog.show()
    }

    private fun mostrarEdicao(ponto: Localizacao) {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_edicao)

        val etDescricao = dialog.findViewById<EditText>(R.id.etDescricao)
        val etNome = dialog.findViewById<EditText>(R.id.etNome)
        dialog.findViewById<ImageView>(R.id.ivFoto).setImageURI(Uri.parse(ponto.imageUri))

        etNome.setText(ponto.nome)
        etDescricao.setText(ponto.descricao)

        dialog.findViewById<Button>(R.id.btnSalvar).setOnClickListener {
            ponto.nome = etNome.text.toString()
            ponto.descricao = etDescricao.text.toString()
            db.atualizar(ponto)
            carregarLista()
            dialog.dismiss()
            Toast.makeText(this, "Ponto atualizado!", Toast.LENGTH_SHORT).show()
        }
        dialog.findViewById<Button>(R.id.btnCancelar).setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }
}