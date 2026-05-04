package com.utama.tugasmandiri

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.utama.tugasmandiri.databinding.FragmentProfileBinding

class ProfileFragment : Fragment() {

        private var _binding: FragmentProfileBinding? = null
        private val binding get() = _binding!!

        override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View {
            _binding = FragmentProfileBinding.inflate(inflater, container, false)
            return binding.root
        }

        override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
            super.onViewCreated(view, savedInstanceState)

            // Ambil data dari SharedPreferences
            val sessionManager = SessionManager(requireContext())
            val username = sessionManager.getUsername()

            // Ambil statistik dari SQLite
            val repo     = ServiceRepository(requireContext())
            val total    = repo.semuaService().size
            val diproses = repo.jumlahDiproses()
            val selesai  = repo.jumlahSelesai()

            // Tampilkan profil pelanggan
            // Sesuai id di fragment_profil.xml:
            // tvNamaProfil, tvJabatan, tvInfoUsername, tvInfoHP
            // tvJmlServis, tvJmlSelesai, tvJmlProses, btnKeluar
            binding.tvNamaProfil.text   = username
            binding.tvStatus.text      = "Pelanggan Service Elektronik"
            binding.tvInfoUsername.text = username
            binding.tvInfoHP.text       = "+62 812-3456-7890"

            // Statistik riwayat servis pelanggan (sesuai id XML)
            binding.tvJmlServis.text = total.toString()
            binding.tvJmlSelesai.text = selesai.toString()
            binding.tvJmlProses.text  = diproses.toString()

            // Tombol keluar dengan konfirmasi
            binding.btnKeluar.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Konfirmasi Keluar")
                    .setMessage("Apakah Anda yakin ingin keluar dari akun $username?")
                    .setPositiveButton("Keluar") { _, _ ->
                        sessionManager.hapusSesi()
                        Toast.makeText(
                            requireContext(),
                            "Sampai jumpa, $username! 👋",
                            Toast.LENGTH_SHORT
                        ).show()
                        val intent = Intent(requireActivity(), LoginActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        }

        override fun onDestroyView() {
            super.onDestroyView()
            _binding = null
        }
    }
