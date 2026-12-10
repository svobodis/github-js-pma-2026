package com.example.myapp014achristmasapp

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.myapp014achristmasapp.databinding.FragmentTreeBinding
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class TreeFragment : Fragment() {

    private var _binding: FragmentTreeBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: UserPreferencesRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTreeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repository = UserPreferencesRepository(requireContext())

        val starViews = listOf(
            binding.ivStar1,
            binding.ivStar2,
            binding.ivStar3,
            binding.ivStar4,
            binding.ivStar5
        )

        viewLifecycleOwner.lifecycleScope.launch {
            combine(
                repository.playerNameFlow,
                repository.jerseyNumberFlow,
                repository.starsCountFlow
            ) { name, jersey, stars ->
                Triple(name, jersey, stars)
            }.collect { (name, jersey, stars) ->
                val displayName = "$name (#$jersey)"
                binding.tvPlayerInfo.text = getString(R.string.tree_player_stars, displayName, stars)

                val goldColor = ContextCompat.getColor(requireContext(), R.color.christmas_gold)
                val grayColor = Color.parseColor("#BDBDBD")

                // Postupně rozsvítíme 1. až 5. hvězdu podle počtu splněných úkolů
                starViews.forEachIndexed { index, imageView ->
                    if (stars > index) {
                        imageView.setColorFilter(goldColor)
                    } else {
                        imageView.setColorFilter(grayColor)
                    }
                }

                // Při 5 a více hvězdičkách se rozsvítí i velká hvězda na špičce stromečku
                if (stars >= 5) {
                    binding.ivTopStar.setColorFilter(goldColor)
                } else {
                    binding.ivTopStar.setColorFilter(grayColor)
                }

                // Změna motivační zprávy
                when {
                    stars == 0 -> binding.tvLevelMessage.setText(R.string.tree_level_1)
                    stars < 5 -> binding.tvLevelMessage.setText(R.string.tree_level_2)
                    else -> binding.tvLevelMessage.setText(R.string.tree_level_3)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}