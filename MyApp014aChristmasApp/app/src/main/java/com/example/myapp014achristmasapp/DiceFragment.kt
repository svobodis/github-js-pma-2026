package com.example.myapp014achristmasapp

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.myapp014achristmasapp.databinding.FragmentDiceBinding
import kotlinx.coroutines.launch

class DiceFragment : Fragment() {

    private var _binding: FragmentDiceBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: UserPreferencesRepository
    private var currentChallenge: HandballChallenge? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDiceBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repository = UserPreferencesRepository(requireContext())

        // Na začátku zobrazíme originální černo-bílý házenkářský míč bez přebarvení
        showOriginalIcon(R.drawable.ic_ball)

        // Živé sledování počtu hvězdiček z DataStore
        viewLifecycleOwner.lifecycleScope.launch {
            repository.starsCountFlow.collect { stars ->
                binding.tvStarsCount.text = stars.toString()
            }
        }

        // Tlačítko "Hoď vánočním míčem" s animací rotace
        binding.btnRoll.setOnClickListener {
            binding.btnRoll.isEnabled = false
            binding.btnComplete.isEnabled = false

            // Při rotaci zobrazíme originální černo-bílý míč
            showOriginalIcon(R.drawable.ic_ball)
            binding.tvChallengeTitle.text = "..."
            binding.tvChallengeDesc.text = ""

            binding.ivChallengeIcon.animate()
                .rotationBy(720f)
                .scaleX(1.25f)
                .scaleY(1.25f)
                .setDuration(550)
                .setInterpolator(OvershootInterpolator())
                .withEndAction {
                    if (_binding == null) return@withEndAction

                    binding.ivChallengeIcon.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(150)
                        .start()

                    val available = ChallengeRepository.challenges.filter { it != currentChallenge }
                    val nextChallenge = available.random()
                    currentChallenge = nextChallenge

                    // Nastavíme ikonu a barvu podle toho, o jaký obrázek jde
                    when (nextChallenge.iconResId) {
                        R.drawable.ic_ball -> showOriginalIcon(R.drawable.ic_ball)
                        R.drawable.ic_star -> showTintedIcon(R.drawable.ic_star, R.color.christmas_gold)
                        R.drawable.ic_gift -> showTintedIcon(R.drawable.ic_gift, R.color.christmas_red)
                        else -> showTintedIcon(nextChallenge.iconResId, R.color.christmas_green)
                    }

                    binding.tvChallengeTitle.setText(nextChallenge.titleResId)
                    binding.tvChallengeDesc.setText(nextChallenge.descriptionResId)

                    binding.btnRoll.isEnabled = true
                    binding.btnComplete.isEnabled = true
                }
                .start()
        }

        // Tlačítko "Splněno! (+1 hvězdička)"
        binding.btnComplete.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                repository.addStar()

                showTintedIcon(R.drawable.ic_star, R.color.christmas_gold)
                binding.ivChallengeIcon.animate()
                    .rotationBy(360f)
                    .setDuration(400)
                    .start()

                Toast.makeText(requireContext(), R.string.toast_star_added, Toast.LENGTH_SHORT).show()
                binding.btnComplete.isEnabled = false
            }
        }
    }

    // Zobrazí ikonu v jejích původních barvách (zruší jakýkoliv tint)
    private fun showOriginalIcon(resId: Int) {
        binding.ivChallengeIcon.setImageResource(resId)
        ImageViewCompat.setImageTintList(binding.ivChallengeIcon, null)
    }

    // Zobrazí ikonu obarvenou zvolenou barvou z colors.xml
    private fun showTintedIcon(resId: Int, colorResId: Int) {
        binding.ivChallengeIcon.setImageResource(resId)
        val color = ContextCompat.getColor(requireContext(), colorResId)
        ImageViewCompat.setImageTintList(binding.ivChallengeIcon, ColorStateList.valueOf(color))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}