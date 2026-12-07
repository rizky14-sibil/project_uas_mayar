package com.example.nearme.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.nearme.R
import com.example.nearme.data.Prefs
import com.example.nearme.model.Tempat
import com.example.nearme.util.formatJarak

class TempatAdapter(
    context: Context,
    private var daftar: List<Tempat>,
    private val onKlik: (Tempat) -> Unit,
    private val onFavoritBerubah: () -> Unit = {}
) : RecyclerView.Adapter<TempatAdapter.TempatViewHolder>() {

    private val ctx: Context = context.applicationContext
    private var favoritIds: Set<Long> = Prefs.idFavorit(ctx)

    class TempatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNama: TextView = itemView.findViewById(R.id.tvNama)
        val tvKategori: TextView = itemView.findViewById(R.id.tvKategori)
        val tvAlamat: TextView = itemView.findViewById(R.id.tvAlamat)
        val tvJarak: TextView = itemView.findViewById(R.id.tvJarak)
        val tvFavorit: TextView = itemView.findViewById(R.id.tvFavorit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TempatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tempat, parent, false)
        return TempatViewHolder(view)
    }

    override fun onBindViewHolder(holder: TempatViewHolder, position: Int) {
        val t = daftar[position]
        holder.tvNama.text = t.nama
        holder.tvKategori.text = t.kategori
        holder.tvAlamat.text = t.alamat
        holder.tvJarak.text = formatJarak(t.jarakMeter)
        holder.tvFavorit.text = if (t.id in favoritIds) "★" else "☆"

        holder.itemView.setOnClickListener { onKlik(t) }

        holder.tvFavorit.setOnClickListener {
            Prefs.toggleFavorit(ctx, t)
            favoritIds = Prefs.idFavorit(ctx)
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) notifyItemChanged(pos)
            onFavoritBerubah()
        }
    }

    override fun getItemCount(): Int = daftar.size

    fun perbarui(dataBaru: List<Tempat>) {
        daftar = dataBaru
        favoritIds = Prefs.idFavorit(ctx)
        notifyDataSetChanged()
    }

    /** Dipanggil saat kembali dari layar lain supaya bintang favorit ikut terbarui. */
    fun segarkan() {
        favoritIds = Prefs.idFavorit(ctx)
        notifyDataSetChanged()
    }
}
