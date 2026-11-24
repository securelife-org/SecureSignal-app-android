/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.thoughtcrime.securesms.webrtc.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.net.Uri
import android.os.Handler
import android.os.Looper
import org.signal.core.util.concurrent.SignalExecutors
import org.signal.core.util.logging.Log
import org.thoughtcrime.securesms.R
import org.thoughtcrime.securesms.keyvalue.SettingsValues
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

object CallEndTonePlayer {
  private val TAG = Log.tag(CallEndTonePlayer::class.java)
  private const val SAMPLE_RATE = 44100
  private const val CUSTOM_TONE_MAX_DURATION_MS = 1800L

  private val mainHandler = Handler(Looper.getMainLooper())
  private val playbackToken = AtomicInteger(0)

  @Volatile
  private var activeMediaPlayer: MediaPlayer? = null

  @Volatile
  private var activeAudioTrack: AudioTrack? = null

  fun playPreview(context: Context, tone: SettingsValues.CallEndTone, customUri: Uri?) {
    play(
      context = context,
      tone = tone,
      customUri = customUri,
      volume = 0.8f,
      isInCall = false
    )
  }

  fun play(
    context: Context,
    tone: SettingsValues.CallEndTone,
    customUri: Uri?,
    volume: Float = 1.0f,
    isInCall: Boolean = true
  ) {
    val token = playbackToken.incrementAndGet()
    stopActive()

    if (tone == SettingsValues.CallEndTone.NONE) {
      return
    }

    val appContext = context.applicationContext
    val clampedVolume = volume.coerceIn(0.1f, 1.0f)

    when (tone) {
      SettingsValues.CallEndTone.NONE -> Unit
      SettingsValues.CallEndTone.CLASSIC_BEEP -> {
        playGeneratedPcm(
          token = token,
          samples = buildClassicBeepSamples(),
          volume = clampedVolume,
          isInCall = isInCall
        )
      }
      SettingsValues.CallEndTone.TWO_TONE_DROP -> {
        playGeneratedPcm(
          token = token,
          samples = buildTwoToneDropSamples(),
          volume = clampedVolume,
          isInCall = isInCall
        )
      }
      SettingsValues.CallEndTone.CUSTOM_URI -> {
        if (customUri != null) {
          playUri(
            context = appContext,
            token = token,
            uri = customUri,
            volume = clampedVolume,
            isInCall = isInCall
          )
        } else {
          playDefaultRaw(appContext, token, clampedVolume, isInCall)
        }
      }
      SettingsValues.CallEndTone.DEFAULT -> {
        playDefaultRaw(appContext, token, clampedVolume, isInCall)
      }
    }
  }

  private fun stopActive() {
    mainHandler.removeCallbacksAndMessages(null)
    val player = activeMediaPlayer
    activeMediaPlayer = null
    if (player != null) {
      runCatching {
        if (player.isPlaying) {
          player.stop()
        }
      }
      runCatching { player.release() }
    }

    val track = activeAudioTrack
    activeAudioTrack = null
    if (track != null) {
      runCatching {
        track.pause()
        track.flush()
      }
      runCatching { track.release() }
    }
  }

  private fun buildAudioAttributes(isInCall: Boolean): AudioAttributes {
    val usage = if (isInCall) {
      AudioAttributes.USAGE_VOICE_COMMUNICATION
    } else {
      AudioAttributes.USAGE_NOTIFICATION
    }
    return AudioAttributes.Builder()
      .setUsage(usage)
      .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
      .build()
  }

  private fun playDefaultRaw(context: Context, token: Int, volume: Float, isInCall: Boolean) {
    SignalExecutors.BOUNDED_IO.execute {
      if (playbackToken.get() != token) return@execute
      var player: MediaPlayer? = null
      try {
        val afd = context.resources.openRawResourceFd(R.raw.webrtc_disconnected) ?: return@execute
        player = MediaPlayer().apply {
          setAudioAttributes(buildAudioAttributes(isInCall))
          afd.use { descriptor ->
            setDataSource(descriptor.fileDescriptor, descriptor.startOffset, descriptor.length)
          }
          setVolume(volume, volume)
          setOnCompletionListener { mp ->
            releasePlayerIfCurrent(mp)
          }
          setOnErrorListener { mp, _, _ ->
            releasePlayerIfCurrent(mp)
            true
          }
          prepare()
        }
        if (playbackToken.get() != token) {
          player.release()
          return@execute
        }
        activeMediaPlayer = player
        player.start()
      } catch (t: Throwable) {
        Log.w(TAG, "Failed to play default disconnect tone", t)
        player?.let { releasePlayerIfCurrent(it) }
      }
    }
  }

  private fun playUri(context: Context, token: Int, uri: Uri, volume: Float, isInCall: Boolean) {
    SignalExecutors.BOUNDED_IO.execute {
      if (playbackToken.get() != token) return@execute
      var player: MediaPlayer? = null
      try {
        player = MediaPlayer().apply {
          setAudioAttributes(buildAudioAttributes(isInCall))
          setDataSource(context, uri)
          setVolume(volume, volume)
          setOnCompletionListener { mp ->
            releasePlayerIfCurrent(mp)
          }
          setOnErrorListener { mp, _, _ ->
            releasePlayerIfCurrent(mp)
            true
          }
          prepare()
        }
        if (playbackToken.get() != token) {
          player.release()
          return@execute
        }
        activeMediaPlayer = player
        player.start()
        mainHandler.postDelayed({
          if (playbackToken.get() == token) {
            releasePlayerIfCurrent(player)
          }
        }, CUSTOM_TONE_MAX_DURATION_MS)
      } catch (t: Throwable) {
        Log.w(TAG, "Failed to play custom disconnect tone URI, falling back to default", t)
        player?.let { releasePlayerIfCurrent(it) }
        playDefaultRaw(context, token, volume, isInCall)
      }
    }
  }

  private fun playGeneratedPcm(token: Int, samples: ShortArray, volume: Float, isInCall: Boolean) {
    SignalExecutors.BOUNDED_IO.execute {
      if (playbackToken.get() != token) return@execute
      var track: AudioTrack? = null
      try {
        val byteSize = samples.size * 2
        val format = AudioFormat.Builder()
          .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
          .setSampleRate(SAMPLE_RATE)
          .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
          .build()

        track = AudioTrack.Builder()
          .setAudioAttributes(buildAudioAttributes(isInCall))
          .setAudioFormat(format)
          .setTransferMode(AudioTrack.MODE_STATIC)
          .setBufferSizeInBytes(byteSize)
          .build()

        track.write(samples, 0, samples.size)
        track.setVolume(volume)

        if (playbackToken.get() != token) {
          track.release()
          return@execute
        }

        activeAudioTrack = track
        track.play()

        val durationMs = ((samples.size * 1000L) / SAMPLE_RATE) + 120L
        mainHandler.postDelayed({
          if (playbackToken.get() == token) {
            releaseTrackIfCurrent(track)
          }
        }, durationMs)
      } catch (t: Throwable) {
        Log.w(TAG, "Failed to synthesize disconnect tone", t)
        track?.let { releaseTrackIfCurrent(it) }
      }
    }
  }

  private fun releasePlayerIfCurrent(player: MediaPlayer) {
    if (activeMediaPlayer === player) {
      activeMediaPlayer = null
    }
    runCatching {
      if (player.isPlaying) {
        player.stop()
      }
    }
    runCatching { player.release() }
  }

  private fun releaseTrackIfCurrent(track: AudioTrack) {
    if (activeAudioTrack === track) {
      activeAudioTrack = null
    }
    runCatching {
      track.pause()
      track.flush()
    }
    runCatching { track.release() }
  }

  private fun buildClassicBeepSamples(): ShortArray {
    return synthesizeSegment(frequencyHz = 440.0, durationMs = 180, amplitude = 0.45)
  }

  private fun buildTwoToneDropSamples(): ShortArray {
    val first = synthesizeSegment(frequencyHz = 620.0, durationMs = 120, amplitude = 0.45)
    val gapCount = (SAMPLE_RATE * 30) / 1000
    val second = synthesizeSegment(frequencyHz = 420.0, durationMs = 180, amplitude = 0.45)
    val result = ShortArray(first.size + gapCount + second.size)
    first.copyInto(result, destinationOffset = 0)
    second.copyInto(result, destinationOffset = first.size + gapCount)
    return result
  }

  private fun synthesizeSegment(frequencyHz: Double, durationMs: Int, amplitude: Double): ShortArray {
    val count = (SAMPLE_RATE * durationMs) / 1000
    val fadeSamples = min(count / 5, (SAMPLE_RATE * 15) / 1000)
    val samples = ShortArray(count)
    for (i in 0 until count) {
      val env = when {
        i < fadeSamples -> i.toDouble() / fadeSamples.coerceAtLeast(1)
        i >= count - fadeSamples -> (count - 1 - i).toDouble() / fadeSamples.coerceAtLeast(1)
        else -> 1.0
      }
      val angle = 2.0 * PI * frequencyHz * i / SAMPLE_RATE
      samples[i] = (sin(angle) * amplitude * env * Short.MAX_VALUE).toInt().toShort()
    }
    return samples
  }
}
