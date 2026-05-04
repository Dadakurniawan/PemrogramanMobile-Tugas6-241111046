package com.utama.tugasmandiri

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.utama.tugasmandiri.databinding.FragmentHomeBinding

    class HomeFragment : Fragment() {

        private var _binding: FragmentHomeBinding? = null
        private val binding get() = _binding!!

        override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View {
            _binding = FragmentHomeBinding.inflate(inflater, container, false)
            return binding.root
        }

        override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
            super.onViewCreated(view, savedInstanceState)

            // Ambil username dari SharedPreferences
            val sessionManager = SessionManager(requireContext())
            val username = sessionManager.getUsername()

            // Ambil data dari SQLite
            val repo           = ServiceRepository(requireContext())
            val semuaService   = repo.semuaService()
            val totalService   = semuaService.size
            val jumlahDiproses = repo.jumlahDiproses()
            val jumlahSelesai  = repo.jumlahSelesai()

            // Header: nama pelanggan dari SharedPreferences
            binding.tvNamaPengguna.text = username

            // Ringkasan statistik servis dari SQLite
            binding.tvTotalMasuk.text  = totalService.toString()
            binding.tvDalamProses.text = jumlahDiproses.toString()
            binding.tvSelesai.text     = jumlahSelesai.toString()

            // Kartu "Status Servis Terakhir" — tampilkan data pertama dari DB
            if (semuaService.isNotEmpty()) {
                val terakhir = semuaService.first()
                binding.tvNamaBarang.text = terakhir.type
                // tvStatusServis dipakai untuk tampilkan status teks
                binding.tvStatusServis.text = when {
                    jumlahDiproses > 0 -> "🟡 Sedang Diperbaiki"
                    jumlahSelesai > 0  -> "✅ Selesai"
                    else               -> "🔵 Menunggu Antrian"
                }
                binding.tvTanggalMasuk.text = "Teknisi: ${terakhir.technician}"
            } else {
                binding.tvNamaBarang.text   = "Belum ada servis"
                binding.tvStatusServis.text = "Silakan pilih layanan"
                binding.tvTanggalMasuk.text = ""
            }

            // Shortcut card → ListFragment (Daftar Layanan)
            binding.cardServiceMenu.setOnClickListener {
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, ListFragment())
                    .addToBackStack(null)
                    .commit()
            }

            // Card Sparepart → info saja untuk pelanggan
            binding.cardSparepartMenu.setOnClickListener {
                Toast.makeText(
                    requireContext(),
                    "Hubungi toko untuk informasi sparepart:\n📞 021-1234-5678",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        override fun onDestroyView() {
            super.onDestroyView()
            _binding = null
        }
    }

