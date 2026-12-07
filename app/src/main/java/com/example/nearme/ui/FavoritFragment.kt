package com.example.nearme.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.nearme.DetailActivity
import com.example.nearme.R
import com.example.nearme.adapter.TempatAdapter
import com.example.nearme.data.Prefs
import com.example.nearme.util.hitungJarak

class FavoritFragment : Fragment() {

    private lateinit var adapter: TempatAdapter
    private lateinit var tvKosong: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_favorit, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        tvKosong = view.findViewById(R.id.tvKosong)
        val recycler = view.findViewById<RecyclerView>(R.id.recyclerFavorit)

        adapter = TempatAdapter(
            context = requireContext(),
            daftar = emptyList(),
            onKlik = { tempat ->
                startActivity(DetailActivity.buatIntent(requireContext(), tempat))
            },
            onFavoritBerubah = { muatData() }   // tempat yang di-unfavorit langsung hilang
        )
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        muatData()
    }

    private fun muatData() {
        val ctx = requireContext()
        val lokasi = Prefs.ambilLokasi(ctx)

        val daftar = Prefs.ambilFavorit(ctx)
            .map { t ->
                if (lokasi != null) {
                    t.copy(jarakMeter = hitungJarak(lokasi.first, lokasi.second, t.latitude, t.longitude))
                } else t
            }
            .sortedBy { if (it.jarakMeter < 0) Float.MAX_VALUE else it.jarakMeter }

        adapter.perbarui(daftar)
        tvKosong.visibility = if (daftar.isEmpty()) View.VISIBLE else View.GONE
    }
}
