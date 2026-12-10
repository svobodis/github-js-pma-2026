package com.example.myapp014achristmasapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.myapp014achristmasapp.databinding.FragmentSettingsBinding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: UserPreferencesRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repository = UserPreferencesRepository(requireContext())

        // Předvyplníme aktuálně uložené hodnoty z DataStore (pomocí .first() jen jednou při otevření)
        viewLifecycleOwner.lifecycleScope.launch {
            binding.etPlayerName.setText(repository.playerNameFlow.first())
            binding.etJerseyNumber.setText(repository.jerseyNumberFlow.first().toString())
        }

        // Uložení jména a čísla dresu
        binding.btnSave.setOnClickListener {
            val name = binding.etPlayerName.text.toString().trim()
                .ifEmpty { getString(R.string.default_player_name) }
            val jersey = binding.etJerseyNumber.text.toString().toIntOrNull() ?: 7

            viewLifecycleOwner.lifecycleScope.launch {
                repository.saveProfile(name, jersey)
                Toast.makeText(requireContext(), R.string.toast_saved, Toast.LENGTH_SHORT).show()
            }
        }

        // Vynulování hvězdiček
        binding.btnReset.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                repository.resetStars()
                Toast.makeText(requireContext(), R.string.toast_reset, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}