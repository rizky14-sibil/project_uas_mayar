package com.example.nearme.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.nearme.R
import com.example.nearme.data.Prefs

class PengaturanFragment : Fragment() {

    private val opsiRadius = listOf("500 m" to 500, "1 km" to 1000, "2 km" to 2000, "3 km" to 3000)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_pengaturan, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val ctx = requireContext()

        val spinnerRadius = view.findViewById<Spinner>(R.id.spinnerRadius)
        val btnSimpan = view.findViewById<Button>(R.id.btnSimpan)

        spinnerRadius.adapter = ArrayAdapter(
            ctx, android.R.layout.simple_spinner_dropdown_item, opsiRadius.map { it.first }
        )
        val indeks = opsiRadius.indexOfFirst { it.second == Prefs.ambilRadius(ctx) }
        spinnerRadius.setSelection(if (indeks >= 0) indeks else 1)

        btnSimpan.setOnClickListener {
            val meter = opsiRadius[spinnerRadius.selectedItemPosition].second
            Prefs.simpanRadius(ctx, meter)
            Toast.makeText(ctx, "Tersimpan. Buka tab Jelajah untuk melihat hasilnya.", Toast.LENGTH_SHORT).show()
        }
    }
}
