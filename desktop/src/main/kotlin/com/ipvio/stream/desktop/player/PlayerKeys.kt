package com.ipvio.stream.desktop.player

import com.ipvio.stream.LiveKeyLogic

/**
 * The keys the player understands: the remote keys that the window package (`RemoteKey`, `Shortcuts`) makes out of the
 * keyboard and the mouse, plus the digits.
 */
enum class PlayerKey { PLAY_PAUSE, PLAY, PAUSE, LEFT, RIGHT, UP, DOWN, OK, MENU, NEXT, PREVIOUS, CHANNEL_UP, CHANNEL_DOWN, FORWARD, REWIND, DIGIT, OTHER }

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

sealed interface PlayerAction {
    /** Not for the player: the focused control gets the key. */
    data object Pass : PlayerAction

    /** Used up without doing anything. */
    data object Ignore : PlayerAction

    data object TogglePlay : PlayerAction
    data object Play : PlayerAction
    data object Pause : PlayerAction

    /** One jump of the viewer's jump size. */
    data class Seek(val direction: Int) : PlayerAction

    /** The arrow is held. */
    data class SeekHeld(val direction: Int) : PlayerAction

    /** OK during a seek: jump now and keep playing. */
    data object ConfirmSeek : PlayerAction

    data class Zap(val step: Int) : PlayerAction
    data object LastChannel : PlayerAction
    data class TypeDigit(val digit: Int) : PlayerAction
    data object CommitDigits : PlayerAction

    /** A digit in a movie: 0 to 90 %. */
    data class JumpPercent(val tenth: Int) : PlayerAction

    data object OpenChannels : PlayerAction
    data object OpenGuide : PlayerAction
    data class ShowControls(val focusSeekBar: Boolean) : PlayerAction

    data object NextEpisode : PlayerAction
    data object PreviousEpisode : PlayerAction
    data object NextShow : PlayerAction
    data object PreviousShow : PlayerAction

    /** OK on a movie that plays: pause and show the controls, or play again. */
    data object OkPlayPause : PlayerAction
}

/** The same order of rules as the key handling of PlayerScreen (Back is [BackKeyRule]). */
object PlayerKeys {
    /** [repeat] = the key is held and this is not its first press; [digit] only with [PlayerKey.DIGIT]. */
    fun action(key: PlayerKey, state: KeyState, repeat: Boolean = false, digit: Int = -1): PlayerAction {
        val arrow = key == PlayerKey.LEFT || key == PlayerKey.RIGHT
        if (repeat) {
            // A held arrow seeks faster; in an open menu the focus still moves with the first press only
            if (!arrow) return PlayerAction.Pass
            return if (!state.live && !state.open) PlayerAction.SeekHeld(if (key == PlayerKey.RIGHT) 1 else -1) else PlayerAction.Ignore
        }
        val live = state.live
        val number = !state.panel && !state.channelList && !state.guide && digit in 0..9 && key == PlayerKey.DIGIT
        return when {
            key == PlayerKey.PLAY_PAUSE -> PlayerAction.TogglePlay
            key == PlayerKey.PLAY -> PlayerAction.Play
            key == PlayerKey.PAUSE -> PlayerAction.Pause
            key == PlayerKey.FORWARD && !live -> PlayerAction.Seek(1)
            key == PlayerKey.REWIND && !live -> PlayerAction.Seek(-1)
            key == PlayerKey.NEXT && live -> PlayerAction.Zap(1)
            key == PlayerKey.PREVIOUS && live -> PlayerAction.Zap(-1)
            key == PlayerKey.CHANNEL_UP && live -> PlayerAction.Zap(1)
            key == PlayerKey.CHANNEL_DOWN && live -> PlayerAction.Zap(-1)
            key == PlayerKey.NEXT && state.archive -> PlayerAction.NextShow
            key == PlayerKey.PREVIOUS && state.archive -> PlayerAction.PreviousShow
            key == PlayerKey.NEXT && !live && state.hasNext -> PlayerAction.NextEpisode
            key == PlayerKey.PREVIOUS && !live && state.hasPrevious -> PlayerAction.PreviousEpisode
            number && live -> if (!state.digitsTyped && digit == 0) PlayerAction.LastChannel else PlayerAction.TypeDigit(digit)
            number && !state.controls && state.hasDuration -> PlayerAction.JumpPercent(digit)
            live && state.digitsTyped && key == PlayerKey.OK -> PlayerAction.CommitDigits
            state.open -> PlayerAction.Pass
            key == PlayerKey.LEFT -> if (live) PlayerAction.OpenChannels else PlayerAction.Seek(-1)
            key == PlayerKey.RIGHT -> if (live) PlayerAction.OpenGuide else PlayerAction.Seek(1)
            key == PlayerKey.OK -> when {
                state.nextCard -> PlayerAction.NextEpisode
                live -> PlayerAction.ShowControls(focusSeekBar = false)
                state.seeking -> PlayerAction.ConfirmSeek
                // Shortly after a seek OK confirms it and keeps playing instead of pausing
                state.seekedRecently -> PlayerAction.Play
                else -> PlayerAction.OkPlayPause
            }
            key == PlayerKey.UP -> if (live) PlayerAction.Zap(LiveKeyLogic.zapStep(up = true, upIsNext = state.upIsNext)) else PlayerAction.ShowControls(focusSeekBar = true)
            key == PlayerKey.DOWN -> if (live) PlayerAction.Zap(LiveKeyLogic.zapStep(up = false, upIsNext = state.upIsNext)) else PlayerAction.ShowControls(focusSeekBar = false)
            key == PlayerKey.MENU -> PlayerAction.ShowControls(focusSeekBar = false)
            else -> PlayerAction.Pass
        }
    }
}
