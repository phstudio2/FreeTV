package com.phstudio.freetv.player

import android.app.Dialog
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.TrackGroup
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.phstudio.freetv.R
import java.util.Locale

@UnstableApi
class TrackSelectionDialogFragment : DialogFragment(), Player.Listener {
    companion object {
        private const val ARG_TYPE = "trackType"

        fun newInstance(type: @C.TrackType Int) = TrackSelectionDialogFragment().apply {
            arguments = bundleOf(ARG_TYPE to type)
        }
    }

    private val player: Player get() = (requireActivity() as PlayerActivity).player
    private val type get() = requireArguments().getInt(ARG_TYPE)
    private var groups = emptyList<Tracks.Group>()
    private lateinit var labels: ArrayAdapter<String>

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = MaterialAlertDialogBuilder(requireContext())
        labels = ArrayAdapter(builder.context, android.R.layout.simple_list_item_single_choice)
        return builder
            .setTitle(if (type == C.TRACK_TYPE_AUDIO) R.string.select_audio_track else R.string.select_subtitle_track)
            .setSingleChoiceItems(labels, -1) { dialog, index ->
                if (groups.isEmpty()) return@setSingleChoiceItems
                val group = groups.getOrNull(index)
                val params = player.trackSelectionParameters.buildUpon()
                    .setTrackTypeDisabled(type, group == null)
                if (group != null) {
                    val track = (0 until group.length).first { group.isTrackSupported(it) }
                    params.setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, track))
                }
                player.trackSelectionParameters = params.build()
                dialog.dismiss()
            }
            .create()
    }

    override fun onStart() {
        super.onStart()
        player.addListener(this)
        onTracksChanged(player.currentTracks)
    }

    override fun onStop() {
        player.removeListener(this)
        super.onStop()
    }

    override fun onTracksChanged(tracks: Tracks) {
        // After process recreation the new player may still be loading the manifest.
        groups = tracks.groups.filter { it.type == type && it.isSupported }
        val list = (requireDialog() as AlertDialog).listView
        list.clearChoices()
        labels.setNotifyOnChange(false)
        labels.clear()
        if (groups.isEmpty()) {
            labels.add(getString(if (type == C.TRACK_TYPE_AUDIO) R.string.no_audio_tracks_found else R.string.no_subtitle_tracks_found))
        } else {
            groups.forEachIndexed { index, group -> labels.add(group.mediaTrackGroup.getName(type, index)) }
            labels.add(getString(R.string.disable))
        }
        labels.notifyDataSetChanged()
        list.isEnabled = groups.isNotEmpty()
        if (groups.isNotEmpty()) {
            val selected = groups.indexOfFirst { it.isSelected }
            list.setItemChecked(if (selected < 0) groups.size else selected, true)
        }
    }
}

@UnstableApi
fun TrackGroup.getName(trackType: @C.TrackType Int, index: Int): String {
    val format = this.getFormat(0)
    val language = format.language
    val label = format.label
    return buildString {
        if (label != null) {
            append(label)
        }
        if (isEmpty()) {
            if (trackType == C.TRACK_TYPE_TEXT) {
                append("Subtitle Track #${index + 1}")
            } else {
                append("Audio Track #${index + 1}")
            }
        }
        if (language != null && language != "und") {
            append(" - ")
            append(Locale.forLanguageTag(language).displayLanguage)
        }
    }
}
