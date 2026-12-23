/*
 * Ported in part from VesperTV (https://github.com/NoXqc/VesperTV), lib/services/desktop_audio.dart and
 * lib/widgets/desktop_subtitles.dart.
 * Copyright (C) 2026 VesperTV contributors. SPDX-License-Identifier: GPL-3.0-only
 * Changed for IPVIO Stream (T-486, 2026-12-23): the choice follows IPVIO's language settings and remembered tracks
 * (TrackLogic), labels as in IPVIO's track menu.
 */
package com.ipvio.stream.desktop.player

import com.ipvio.stream.TrackLogic
import com.ipvio.stream.channelLabel
import com.ipvio.stream.codecName
import com.ipvio.stream.langLabel
import com.ipvio.stream.qualityName
import kotlin.math.roundToInt

data class MpvTrack(
    /** mpv's id within its [type], the value of `aid`, `sid` or `vid`. */
    val id: String,
    /** "audio", "sub" or "video". */
    val type: String,
    val lang: String? = null,
    val title: String? = null,
    val codec: String? = null,
    val channels: Int = 0,
    val selected: Boolean = false,
    /** Marked for the hearing impaired. */
    val hearingImpaired: Boolean = false,
) {
    /** Language from the code, else from the title ("Deutsch 5.1"). */
    val language: String? get() = TrackLogic.guess(lang, title)
}

object MpvTracks {
    const val AUDIO = "audio"
    const val SUB = "sub"

    /** The tracks of the open file, read one property at a time (no JSON parser needed). */
    fun read(engine: MpvEngine): List<MpvTrack> {
        val count = engine.property("track-list/count")?.toIntOrNull() ?: return emptyList()
        return (0 until count.coerceIn(0, 200)).mapNotNull { i ->
            fun p(name: String) = engine.property("track-list/$i/$name")?.takeIf { it.isNotBlank() }
            val id = p("id") ?: return@mapNotNull null
            val type = p("type") ?: return@mapNotNull null
            MpvTrack(
                id, type, p("lang"), p("title"), p("codec"),
                p("demux-channel-count")?.toIntOrNull() ?: 0,
                p("selected") == "yes",
                p("hearing-impaired") == "yes",
            )
        }
    }

    /** The label of IPVIO's track menu: name or language, else "Spur n", plus the channel layout. */
    fun label(track: MpvTrack, number: Int): String {
        val base = track.title ?: langLabel(track.lang) ?: "Spur $number"
        val channels = if (track.channels > 0) channelLabel(track.channels) else ""
        return if (channels.isNotEmpty()) "$base · $channels" else base
    }

    /** The audio track for [prefs] (most wanted first); null = leave mpv's choice. */
    fun pickAudio(tracks: List<MpvTrack>, prefs: List<String>): MpvTrack? {
        val audio = tracks.filter { it.type == AUDIO }
        for (lang in prefs) {
            val match = audio.filter { it.language == lang }
            if (match.isNotEmpty()) return match.firstOrNull { it.selected } ?: match.first()
        }
        return null
    }

    /** The language of the audio track that plays. */
    fun selectedAudioLanguage(tracks: List<MpvTrack>): String? = tracks.firstOrNull { it.type == AUDIO && it.selected }?.language

    data class SubtitlePlan(val on: Boolean, val language: String)

    /**
     * Whether a title opens with subtitles and in which language: the remembered choice for the title, else the setting
     * "always". "Only for a foreign audio track" decides later ([TrackLogic.subsWanted]).
     */
    fun subtitlePlan(remembered: Pair<String?, String?>?, subMode: Int, subLanguage: String): SubtitlePlan = SubtitlePlan(
        if (remembered != null) remembered.second != null else subMode == TrackLogic.SUB_ALWAYS,
        remembered?.second ?: subLanguage,
    )

    /** The subtitle track in [language]; with [captions] the one for the hearing impaired first. Null = none. */
    fun pickSubtitle(tracks: List<MpvTrack>, language: String, captions: Boolean): MpvTrack? {
        val wanted = TrackLogic.norm(language) ?: return null
        val match = tracks.filter { it.type == SUB && it.language == wanted }
        return match.firstOrNull { it.hearingImpaired == captions } ?: match.firstOrNull()
    }

    /** Selects [track] of its type; null for subtitles = off. */
    fun select(engine: MpvEngine, type: String, track: MpvTrack?) {
        engine.setProperty(if (type == SUB) "sid" else "aid", track?.id ?: "no")
    }

    /** What is remembered after a choice by hand: (audio language, subtitle language; null = off). */
    fun remembered(tracks: List<MpvTrack>): Pair<String?, String?> {
        val audio = selectedAudioLanguage(tracks)
        val sub = tracks.firstOrNull { it.type == SUB && it.selected }?.language
        return audio to sub
    }
}

/** The line and the badges about the running picture, as PlayerScreen builds them. */
object PictureInfo {
    data class Info(val quality: String, val line: String, val badges: List<String>)

    /** mpv's codec names in the form IPVIO's [codecName] reads. */
    fun codec(mpvCodec: String?): String {
        val c = mpvCodec?.trim()?.lowercase()?.substringBefore(' ').orEmpty()
        return when {
            c.isEmpty() -> ""
            c.startsWith("h264") -> codecName("video/avc")
            c.startsWith("hevc") || c.startsWith("h265") -> codecName("video/hevc")
            c.startsWith("av1") -> codecName("video/av01")
            c.startsWith("mpeg2") -> codecName("video/mpeg2")
            c.startsWith("vp9") -> codecName("video/x-vnd.on2.vp9")
            c.startsWith("aac") -> codecName("audio/mp4a-latm")
            c.startsWith("eac3") -> codecName("audio/eac3")
            c.startsWith("ac3") -> codecName("audio/ac-3")
            else -> c.uppercase()
        }
    }

    /** Null while there is no picture. */
    fun read(engine: MpvEngine): Info? {
        val w = engine.property("video-params/w")?.toIntOrNull() ?: return null
        val h = engine.property("video-params/h")?.toIntOrNull() ?: return null
        if (w <= 0 || h <= 0) return null
        val quality = qualityName(maxOf(h, w * 9 / 16))
        val fps = engine.property("container-fps")?.toDoubleOrNull()
        val video = codec(engine.property("video-format"))
        val audio = codec(engine.property("audio-codec-name"))
        val channels = engine.property("audio-params/channel-count")?.toIntOrNull() ?: 0
        val line = buildString {
            append("${w}×${h}  ·  ").append(quality)
            if (video.isNotEmpty()) append(" · ").append(video)
            if (fps != null && fps > 1) append(" · ${fps.roundToInt()} fps")
            if (audio.isNotEmpty()) {
                append(" · ").append(audio)
                if (channels > 0) append(' ').append(channelLabel(channels))
            }
        }
        val badges = buildList {
            add(quality)
            if (video.isNotEmpty()) add(video)
            if (channels > 2) add(channelLabel(channels))
        }
        return Info(quality, line, badges)
    }
}
