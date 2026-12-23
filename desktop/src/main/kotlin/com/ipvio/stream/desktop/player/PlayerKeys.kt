package com.ipvio.stream.desktop.player

import com.ipvio.stream.LiveKeyLogic

/**
 * The keys of the player. On a PC: Space and the media keys, the arrows, Enter, the menu key, the digits, and Page Up /
 * Page Down for the remote's P+ / P-.
 */
enum class PcKey { PLAY_PAUSE, PLAY, PAUSE, LEFT, RIGHT, UP, DOWN, OK, MENU, NEXT, PREVIOUS, CHANNEL_UP, CHANNEL_DOWN, FORWARD, REWIND, DIGIT, OTHER }

/** What is on screen when a key is pressed. */
data class KeyState(
    val live: Boolean,
    val archive: Boolean = false,
    /** The control bar is shown. */
    val controls: Boolean = false,
    val panel: Boolean = false,
    val channelList: Boolean = false,
    val guide: Boolean = false,
    /** A channel number is being typed. */
    val digitsTyped: Boolean = false,
    /** The "next episode" card is shown. */
    val nextCard: Boolean = false,
    val hasNext: Boolean = false,
    val hasPrevious: Boolean = false,
    /** A seek is being collected. */
    val seeking: Boolean = false,
    /** A jump was made moments ago. */
    val seekedRecently: Boolean = false,
    val hasDuration: Boolean = false,
    /** IPVIO's setting "Up goes to the next channel". */
    val upIsNext: Boolean = false,
) {
    val open: Boolean get() = controls || panel || channelList || guide
}

sealed interface KeyAction {
    /** Not for the player: the focused control gets the key. */
    data object Pass : KeyAction

    /** Used up without doing anything. */
    data object Ignore : KeyAction

    data object TogglePlay : KeyAction
    data object Play : KeyAction
    data object Pause : KeyAction

    /** One jump of the viewer's jump size. */
    data class Seek(val direction: Int) : KeyAction

    /** The arrow is held. */
    data class SeekHeld(val direction: Int) : KeyAction

    /** OK during a seek: jump now and keep playing. */
    data object ConfirmSeek : KeyAction

    data class Zap(val step: Int) : KeyAction
    data object LastChannel : KeyAction
    data class TypeDigit(val digit: Int) : KeyAction
    data object CommitDigits : KeyAction

    /** A digit in a movie: 0 to 90 %. */
    data class JumpPercent(val tenth: Int) : KeyAction

    data object OpenChannels : KeyAction
    data object OpenGuide : KeyAction
    data class ShowControls(val focusSeekBar: Boolean) : KeyAction

    data object NextEpisode : KeyAction
    data object PreviousEpisode : KeyAction
    data object NextShow : KeyAction
    data object PreviousShow : KeyAction

    /** OK on a movie that plays: pause and show the controls, or play again. */
    data object OkPlayPause : KeyAction
}

/** The same order of rules as the key handling of PlayerScreen (Back is [BackKeyRule]). */
object PlayerKeys {
    /** [repeat] = the key is held and this is not its first press; [digit] only with [PcKey.DIGIT]. */
    fun action(key: PcKey, state: KeyState, repeat: Boolean = false, digit: Int = -1): KeyAction {
        val arrow = key == PcKey.LEFT || key == PcKey.RIGHT
        if (repeat) {
            // A held arrow seeks faster; in an open menu the focus still moves with the first press only
            if (!arrow) return KeyAction.Pass
            return if (!state.live && !state.open) KeyAction.SeekHeld(if (key == PcKey.RIGHT) 1 else -1) else KeyAction.Ignore
        }
        val live = state.live
        val number = !state.panel && !state.channelList && !state.guide && digit in 0..9 && key == PcKey.DIGIT
        return when {
            key == PcKey.PLAY_PAUSE -> KeyAction.TogglePlay
            key == PcKey.PLAY -> KeyAction.Play
            key == PcKey.PAUSE -> KeyAction.Pause
            key == PcKey.FORWARD && !live -> KeyAction.Seek(1)
            key == PcKey.REWIND && !live -> KeyAction.Seek(-1)
            key == PcKey.NEXT && live -> KeyAction.Zap(1)
            key == PcKey.PREVIOUS && live -> KeyAction.Zap(-1)
            key == PcKey.CHANNEL_UP && live -> KeyAction.Zap(1)
            key == PcKey.CHANNEL_DOWN && live -> KeyAction.Zap(-1)
            key == PcKey.NEXT && state.archive -> KeyAction.NextShow
            key == PcKey.PREVIOUS && state.archive -> KeyAction.PreviousShow
            key == PcKey.NEXT && !live && state.hasNext -> KeyAction.NextEpisode
            key == PcKey.PREVIOUS && !live && state.hasPrevious -> KeyAction.PreviousEpisode
            number && live -> if (!state.digitsTyped && digit == 0) KeyAction.LastChannel else KeyAction.TypeDigit(digit)
            number && !state.controls && state.hasDuration -> KeyAction.JumpPercent(digit)
            live && state.digitsTyped && key == PcKey.OK -> KeyAction.CommitDigits
            state.open -> KeyAction.Pass
            key == PcKey.LEFT -> if (live) KeyAction.OpenChannels else KeyAction.Seek(-1)
            key == PcKey.RIGHT -> if (live) KeyAction.OpenGuide else KeyAction.Seek(1)
            key == PcKey.OK -> when {
                state.nextCard -> KeyAction.NextEpisode
                live -> KeyAction.ShowControls(focusSeekBar = false)
                state.seeking -> KeyAction.ConfirmSeek
                // Shortly after a seek OK confirms it and keeps playing instead of pausing
                state.seekedRecently -> KeyAction.Play
                else -> KeyAction.OkPlayPause
            }
            key == PcKey.UP -> if (live) KeyAction.Zap(LiveKeyLogic.zapStep(up = true, upIsNext = state.upIsNext)) else KeyAction.ShowControls(focusSeekBar = true)
            key == PcKey.DOWN -> if (live) KeyAction.Zap(LiveKeyLogic.zapStep(up = false, upIsNext = state.upIsNext)) else KeyAction.ShowControls(focusSeekBar = false)
            key == PcKey.MENU -> KeyAction.ShowControls(focusSeekBar = false)
            else -> KeyAction.Pass
        }
    }
}
