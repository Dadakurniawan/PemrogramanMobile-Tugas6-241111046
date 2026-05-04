package com.utama.tugasmandiri

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.utama.tugasmandiri.databinding.FragmentListBinding

class ListFragment : Fragment() {

    private var _binding: FragmentListBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: ServiceRepository
    private lateinit var adapter: ServiceAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = ServiceRepository(requireContext())
        binding.rvServices.layoutManager = LinearLayoutManager(requireContext())

        muatData()
    }

    // READ: tampilkan semua layanan dari SQLite
    private fun muatData() {
        val data = repository.semuaService()
        adapter = ServiceAdapter(data) { service ->
            tampilkanDialogDetail(service)
        }
        binding.rvServices.adapter = adapter
    }

    // Dialog detail layanan dari sudut pandang PELANGGAN
    // Pelanggan hanya bisa melihat detail dan memesan
    private fun tampilkanDialogDetail(service: Service) {
        val statusTeks = when (repository.semuaService()
            .find { it.id == service.id }?.let {
                // ambil status dari DB — gunakan query langsung
                0 // default tampilkan saja
            }) {
            1    -> "🟡 Sedang Diproses"
            2    -> "✅ Selesai"
            else -> "🔵 Tersedia"
        }

        AlertDialog.Builder(requireContext())
            .setTitle("🔧 ${service.type}")
            .setMessage(
                "Deskripsi  : ${service.description}\n" +
                        "Teknisi    : ${service.technician}\n" +
                        "Estimasi   : ${service.getFormattedPrice()}\n" +
                        "Status     : $statusTeks"
            )
            .setPositiveButton("Pesan Servis Ini") { _, _ ->
                // Pelanggan memesan → status jadi Diproses (1)
                repository.updateStatus(service.id, 1)
                Toast.makeText(
                    requireContext(),
                    "✅ Servis '${service.type}' berhasil dipesan!\nTeknisi ${service.technician} akan segera menghubungi Anda.",
                    Toast.LENGTH_LONG
                ).show()
                muatData() // refresh list
            }
            .setNegativeButton("Tutup", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}