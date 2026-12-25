package com.phstudio.freetv.player

import android.annotation.SuppressLint
import android.app.PictureInPictureParams
import android.content.Context
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Rect
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Rational
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.core.content.ContextCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import com.phstudio.freetv.R
import com.phstudio.freetv.R.id
import com.phstudio.freetv.databinding.ActivityPlayerBinding
import com.phstudio.freetv.playlist.M3uParser
import com.phstudio.freetv.ui.EdgeToEdgeActivity
import com.phstudio.freetv.ui.displayLocale
import java.text.NumberFormat

@OptIn(UnstableApi::class)
class PlayerActivity : EdgeToEdgeActivity() {
    override val videoScreen = true

    private lateinit var zoomButton: ImageButton
    private lateinit var pipButton: ImageButton
    private lateinit var screenRotateButton: ImageButton
    private lateinit var playNext: ImageButton
    private lateinit var playPrev: ImageButton
    private lateinit var backButton: ImageButton
    private lateinit var videoName: TextView
    private lateinit var unlockButton: ImageButton
    private lateinit var lockButton: ImageButton
    private lateinit var playerUnlockControls: FrameLayout
    private lateinit var playerLockControls: FrameLayout
    private lateinit var playbackSpeedButton: ImageButton
    private lateinit var audioTrackButton: ImageButton
    private lateinit var subtitleTrackButton: ImageButton

    private lateinit var gestureDetector: GestureDetector
    private lateinit var volumeProgressBar: ProgressBar
    private lateinit var volumeProgressText: TextView
    private lateinit var brightnessProgressBar: ProgressBar
    private lateinit var brightnessProgressText: TextView
    private val volumeHideHandler = Handler(Looper.getMainLooper())
    private val brightnessHideHandler = Handler(Looper.getMainLooper())

    private lateinit var binding: ActivityPlayerBinding
    internal lateinit var player: ExoPlayer
        private set
    private var currentZoom: VideoZoom = VideoZoom.BEST_FIT

    private var resumePlayback = true

    private val isPipSupported: Boolean by lazy {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && packageManager.hasSystemFeature(
            PackageManager.FEATURE_PICTURE_IN_PICTURE
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityPlayerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val headers = PlaybackMetadata.decode(intent.getStringExtra(PlaybackMetadata.HEADERS))
        val httpFactory = DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
            .setDefaultRequestProperties(headers)
        player = ExoPlayer.Builder(this)
            .setAudioAttributes(AudioAttributes.DEFAULT, true)
            .setMediaSourceFactory(DefaultMediaSourceFactory(this).setDataSourceFactory(httpFactory))
            .build()
        savedInstanceState?.let { player.setPlaybackSpeed(it.getFloat("playbackSpeed", 1f)) }
        binding.playerView.player = player

        volumeProgressBar = findViewById(id.volume_progress_bar)
        volumeProgressText = findViewById(id.volume_progress_text)
        brightnessProgressBar = findViewById(id.brightness_progress_bar)
        brightnessProgressText = findViewById(id.brightness_progress_text)
        setupGestureDetector()

        zoomButton = binding.playerView.findViewById(id.btn_video_zoom)
        pipButton = binding.playerView.findViewById(id.btn_pip)
        screenRotateButton = binding.playerView.findViewById(id.screen_rotate)
        playNext = binding.playerView.findViewById(id.btn_play_next)
        playPrev = binding.playerView.findViewById(id.btn_play_prev)
        backButton = binding.playerView.findViewById(id.back_button)
        videoName = binding.playerView.findViewById(id.video_name)
        unlockButton = binding.playerView.findViewById(id.btn_unlock_controls)
        lockButton = binding.playerView.findViewById(id.btn_lock_controls)
        playerUnlockControls = binding.playerView.findViewById(id.player_unlock_controls)
        playerLockControls = binding.playerView.findViewById(id.player_lock_controls)
        playbackSpeedButton = binding.playerView.findViewById(id.btn_playback_speed)
        audioTrackButton = binding.playerView.findViewById(id.btn_audio_track)
        subtitleTrackButton = binding.playerView.findViewById(id.btn_subtitle_track)

        setFullscreen(true)
        if (Build.VERSION.SDK_INT >= 37 && resources.configuration.smallestScreenWidthDp >= 600) {
            // Android 17 ignores orientation requests on large displays.
            screenRotateButton.visibility = View.GONE
        }

        if (!isPipSupported) {
            pipButton.visibility = View.GONE
        }

        val name = intent.getStringExtra("Name")
        videoName.text = name

        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                binding.playerView.keepScreenOn = isPlaying
            }

            override fun onPlayerError(error: PlaybackException) {
                android.util.Log.w("Playback", "Playback failed: ${error.errorCodeName}")
                Toast.makeText(
                    this@PlayerActivity,
                    getString(R.string.NotStream),
                    Toast.LENGTH_LONG
                ).show()
                finish()
            }
        })
        val streamUrl = intent.getStringExtra("Url")
        if (streamUrl.isNullOrBlank()) {
            finish()
            return
        }
        val mediaItem = MediaItem.Builder().setUri(streamUrl)
            .setMimeType(M3uParser.mimeType(intent.getStringExtra(PlaybackMetadata.MIME_TYPE)))
            .build()
        player.setMediaItem(mediaItem)
        if (savedInstanceState != null) {
            resumePlayback = savedInstanceState.getBoolean("playing", true)
            val position = savedInstanceState.getLong("position", C.TIME_UNSET)
            if (position != C.TIME_UNSET) player.seekTo(position)
            currentZoom = VideoZoom.entries.getOrElse(savedInstanceState.getInt("zoom")) { VideoZoom.BEST_FIT }
            applyVideoZoom(currentZoom)
        }

        lockButton.setOnClickListener {
            playerUnlockControls.visibility = View.INVISIBLE
            playerLockControls.visibility = View.VISIBLE
        }

        unlockButton.setOnClickListener {
            playerUnlockControls.visibility = View.VISIBLE
            playerLockControls.visibility = View.INVISIBLE
        }

        backButton.setOnClickListener {
            player.pause()
            onBackPressedDispatcher.onBackPressed()
        }

        playNext.setOnClickListener {
            player.seekTo(player.currentPosition + 5000)
        }

        playPrev.setOnClickListener {
            player.seekTo((player.currentPosition - 5000).coerceAtLeast(0))
        }

        zoomButton.setOnClickListener {
            toggleVideoZoom()
        }

        pipButton.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && isPipSupported) {
                val params = PictureInPictureParams.Builder().setAspectRatio(Rational(16, 9))
                val bounds = Rect()
                val video = binding.playerView.videoSurfaceView ?: binding.playerView
                if (video.getGlobalVisibleRect(bounds)) params.setSourceRectHint(bounds)
                // PiP is an explicit user choice. Home should pause playback.
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) params.setAutoEnterEnabled(false)
                enterPictureInPictureMode(params.build())
            }
        }

        screenRotateButton.setOnClickListener {
            requestedOrientation = when (resources.configuration.orientation) {
                Configuration.ORIENTATION_LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                else -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            }
        }

        playbackSpeedButton.setOnClickListener {
            PlaybackSpeedControlsDialogFragment().show(supportFragmentManager, "PlaybackSpeedSelectionDialog")
        }

        audioTrackButton.setOnClickListener {
            TrackSelectionDialogFragment.newInstance(C.TRACK_TYPE_AUDIO)
                .show(supportFragmentManager, "TrackSelectionDialog")
        }

        subtitleTrackButton.setOnClickListener {
            TrackSelectionDialogFragment.newInstance(C.TRACK_TYPE_TEXT)
                .show(supportFragmentManager, "TrackSelectionDialog")
        }
    }

    override fun onStart() {
        super.onStart()
        if (isFinishing) return
        player.prepare()
        player.playWhenReady = resumePlayback
    }

    override fun onStop() {
        // PiP remains started while visible. Release codecs and audio focus when hidden.
        resumePlayback = player.playWhenReady
        player.pause()
        if (player.isCurrentMediaItemLive) player.seekToDefaultPosition()
        player.stop()
        super.onStop()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putFloat("playbackSpeed", player.playbackParameters.speed)
        outState.putBoolean("playing", if (player.playbackState == Player.STATE_IDLE) resumePlayback else player.playWhenReady)
        if (!player.isCurrentMediaItemLive) outState.putLong("position", player.currentPosition)
        outState.putInt("zoom", currentZoom.ordinal)
        super.onSaveInstanceState(outState)
    }

    private fun toggleVideoZoom() {
        currentZoom = when (currentZoom) {
            VideoZoom.BEST_FIT -> VideoZoom.STRETCH
            VideoZoom.STRETCH -> VideoZoom.CROP
            VideoZoom.CROP -> VideoZoom.HUNDRED_PERCENT
            VideoZoom.HUNDRED_PERCENT -> VideoZoom.BEST_FIT
        }
        applyVideoZoom(currentZoom)
    }

    private fun applyVideoZoom(zoom: VideoZoom) {
        when (zoom) {
            VideoZoom.BEST_FIT -> {
                binding.playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                zoomButton.setImageDrawable(
                    ContextCompat.getDrawable(
                        this@PlayerActivity,
                        R.drawable.ic_fit_screen
                    )
                )
            }

            VideoZoom.STRETCH -> {
                binding.playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FILL
                zoomButton.setImageDrawable(
                    ContextCompat.getDrawable(
                        this@PlayerActivity,
                        R.drawable.ic_aspect_ratio
                    )
                )
            }

            VideoZoom.CROP -> {
                binding.playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                zoomButton.setImageDrawable(
                    ContextCompat.getDrawable(
                        this@PlayerActivity,
                        R.drawable.ic_crop_landscape
                    )
                )

            }

            VideoZoom.HUNDRED_PERCENT -> {
                binding.playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH
                zoomButton.setImageDrawable(
                    ContextCompat.getDrawable(
                        this@PlayerActivity,
                        R.drawable.ic_width_wide
                    )
                )

            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupGestureDetector() {
        gestureDetector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onScroll(
                e1: MotionEvent?,
                e2: MotionEvent,
                distanceX: Float,
                distanceY: Float
            ): Boolean {
                e1?.let {
                    if (playerLockControls.visibility != View.VISIBLE) {
                        val screenWidth = binding.playerView.width
                        if (e1.x < screenWidth / 2) {
                            adjustBrightness(-distanceY)
                        } else {
                            adjustVolume(-distanceY)
                        }
                    }
                }
                return true
            }

            override fun onDoubleTap(e: MotionEvent): Boolean {
                if (player.isPlaying) {
                    player.pause()
                } else {
                    player.play()
                }
                return true
            }

            override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                if (isDestroyed || isFinishing) return false
                if (binding.playerView.isControllerFullyVisible) {
                    binding.playerView.hideController()
                } else {
                    binding.playerView.showController()
                }
                return super.onSingleTapConfirmed(e)
            }
        })

        binding.playerView.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
            true
        }
    }

    private fun adjustVolume(distanceY: Float) {
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)

        val volumeChange = (distanceY * 0.05f).toInt()
        val newVolume = (currentVolume - volumeChange).coerceIn(0, maxVolume)
        audioManager.setStreamVolume(
            AudioManager.STREAM_MUSIC,
            newVolume,
            AudioManager.FLAG_SHOW_UI
        )

        updateVolumeUI()
    }

    private fun adjustBrightness(distanceY: Float) {
        val layoutParams = window.attributes
        val currentBrightness = layoutParams.screenBrightness.takeIf { it >= 0f } ?: 0.5f

        val brightnessChange = (distanceY * 0.002f)
        val newBrightness = (currentBrightness - brightnessChange).coerceIn(0.0f, 1.0f)
        layoutParams.screenBrightness = newBrightness
        window.attributes = layoutParams

        updateBrightnessUI()
    }

    private val percentFormat by lazy { NumberFormat.getPercentInstance(resources.displayLocale) }

    private fun updateVolumeUI() {
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val volumePercentage = (currentVolume.toFloat() / maxVolume * 100).toInt()

        binding.volumeGestureLayout.visibility = View.VISIBLE
        volumeProgressText.text = percentFormat.format(volumePercentage / 100.0)
        volumeProgressBar.progress = volumePercentage
        volumeHideHandler.removeCallbacksAndMessages(null)
        volumeHideHandler.postDelayed({
            binding.volumeGestureLayout.visibility = View.GONE
        }, 2000)
    }

    private fun updateBrightnessUI() {
        val brightnessLevel = (window.attributes.screenBrightness * 100).toInt()

        binding.brightnessGestureLayout.visibility = View.VISIBLE
        brightnessProgressText.text = percentFormat.format(brightnessLevel / 100.0)
        brightnessProgressBar.progress = brightnessLevel
        brightnessHideHandler.removeCallbacksAndMessages(null)
        brightnessHideHandler.postDelayed({
            binding.brightnessGestureLayout.visibility = View.GONE
        }, 2000)
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        binding.playerView.useController = !isInPictureInPictureMode
    }

    override fun onDestroy() {
        volumeHideHandler.removeCallbacksAndMessages(null)
        brightnessHideHandler.removeCallbacksAndMessages(null)
        binding.playerView.setOnTouchListener(null)
        binding.playerView.player = null
        player.release()
        super.onDestroy()
    }
}
