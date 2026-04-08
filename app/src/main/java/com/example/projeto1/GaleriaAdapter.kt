package com.example.projeto1

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.example.projeto1.entity.Localizacao

class GaleriaAdapter(
    private val pontos: List<Localizacao>,
    private val onClickDetalhe: (Localizacao) -> Unit,
    private val onClickDeletar: (Localizacao) -> Unit
) : RecyclerView.Adapter<GaleriaAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imagem: ImageView = view.findViewById(R.id.ivItemFoto)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_galeria, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val ponto = pontos[position]
        holder.imagem.setImageURI(Uri.parse(ponto.imageUri))
        holder.imagem.setOnClickListener { onClickDetalhe(ponto) }
        holder.imagem.setOnLongClickListener {
            onClickDeletar(ponto)
            true
        }
    }

    override fun getItemCount() = pontos.size
}