package com.phstudio.freetv.player

import android.app.Dialog
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.phstudio.freetv.R
import com.phstudio.freetv.databinding.PlaybackSpeedBinding

class PlaybackSpeedControlsDialogFragment : DialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val player = (requireActivity() as PlayerActivity).player
        val binding = PlaybackSpeedBinding.inflate(layoutInflater)
        binding.apply {
            speed.value = player.playbackParameters.speed.round(1)
            speedText.text = speed.value.toString()
            speed.addOnChangeListener { _, value, _ ->
                val newSpeed = value.round(1)
                player.setPlaybackSpeed(newSpeed)
                speedText.text = newSpeed.toString()
            }
            incSpeed.setOnClickListener {
                if (speed.value < 4.0f) speed.value = (speed.value + 0.1f).round(1)
            }
            decSpeed.setOnClickListener {
                if (speed.value > 0.2f) speed.value = (speed.value - 0.1f).round(1)
            }
            resetSpeed.setOnClickListener { speed.value = 1.0f }
        }

        return MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.select_playback_speed)
            .setView(binding.root)
            .create()
    }
}
