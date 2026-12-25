package com.phstudio.freetv.player

import android.app.Dialog
import android.content.res.Resources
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
import com.phstudio.freetv.FreeTvApplication
import com.phstudio.freetv.R
import com.phstudio.freetv.ui.displayLocale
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
        labels = ArrayAdapter(builder.context, R.layout.item_track)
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
        list.isEnabled = groups.isNotEmpty()
        if (groups.isEmpty()) {
            val message = if (type == C.TRACK_TYPE_AUDIO) R.string.no_audio_tracks_found
                else R.string.no_subtitle_tracks_found
            list.adapter = ArrayAdapter(list.context, android.R.layout.simple_list_item_1, listOf(getString(message)))
            return
        }

        labels.setNotifyOnChange(false)
        labels.clear()
        groups.forEachIndexed { index, group ->
            labels.add(group.mediaTrackGroup.getName(type, index, resources))
        }
        labels.add(getString(R.string.disable))
        labels.notifyDataSetChanged()
        if (list.adapter !== labels) list.adapter = labels
        val selected = groups.indexOfFirst { it.isSelected }
        list.setItemChecked(if (selected < 0) groups.size else selected, true)
    }
}

@UnstableApi
fun TrackGroup.getName(trackType: @C.TrackType Int, index: Int): String =
    getName(trackType, index, FreeTvApplication.appResources)

@UnstableApi
private fun TrackGroup.getName(trackType: @C.TrackType Int, index: Int, resources: Resources): String {
    val format = getFormat(0)
    val label = format.label?.takeIf { it.isNotBlank() } ?: resources.getString(
        if (trackType == C.TRACK_TYPE_TEXT) R.string.subtitle_track_number else R.string.audio_track_number,
        index + 1
    )
    val language = format.language?.takeUnless { it.isBlank() || it == "und" } ?: return label
    return "$label - ${Locale.forLanguageTag(language).getDisplayLanguage(resources.displayLocale)}"
}
