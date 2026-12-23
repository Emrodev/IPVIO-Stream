package com.ipvio.stream.desktop.window

import org.junit.Assert.assertEquals
import org.junit.Test

class ShortcutsTest {
    private val typing = KeyContext(textField = true)
    private val player = KeyContext(player = true)

    @Test fun aTextFieldKeepsWhatIsTyped() {
        for (key in listOf(PcKey.SPACE, PcKey.DIGIT, PcKey.LETTER, PcKey.F, PcKey.M, PcKey.BACKSPACE, PcKey.ENTER, PcKey.LEFT, PcKey.PAGE_UP)) {
            assertEquals(key.name, KeyAction.Pass, Shortcuts.action(key, ctx = typing))
            assertEquals(key.name, KeyAction.Pass, Shortcuts.action(key, ctx = KeyContext(textField = true, player = true)))
        }
        assertEquals(KeyAction.Remote(RemoteKey.BACK), Shortcuts.action(PcKey.ESCAPE, ctx = typing))
    }

    @Test fun windowAndSoundKeys() {
        assertEquals(KeyAction.ToggleFullScreen, Shortcuts.action(PcKey.F))
        assertEquals(KeyAction.ToggleFullScreen, Shortcuts.action(PcKey.F11, ctx = typing))
        assertEquals(KeyAction.ToggleFullScreen, Shortcuts.action(PcKey.ENTER, Modifiers(alt = true)))
        assertEquals(KeyAction.ToggleMute, Shortcuts.action(PcKey.M, ctx = player))
    }

    @Test fun escBackspaceAndEnterBecomeRemoteKeys() {
        assertEquals(KeyAction.Remote(RemoteKey.BACK), Shortcuts.action(PcKey.ESCAPE))
        assertEquals(KeyAction.Remote(RemoteKey.BACK), Shortcuts.action(PcKey.BACKSPACE))
        assertEquals(KeyAction.Remote(RemoteKey.BACK), Shortcuts.action(PcKey.LEFT, Modifiers(alt = true)))
        assertEquals(KeyAction.Remote(RemoteKey.OK), Shortcuts.action(PcKey.ENTER))
    }

    @Test fun spaceAndPageKeysActOnlyInThePlayer() {
        assertEquals(KeyAction.Pass, Shortcuts.action(PcKey.SPACE))
        assertEquals(KeyAction.Remote(RemoteKey.PLAY_PAUSE), Shortcuts.action(PcKey.SPACE, ctx = player))
        assertEquals(KeyAction.Remote(RemoteKey.CHANNEL_UP), Shortcuts.action(PcKey.PAGE_UP, ctx = player))
        assertEquals(KeyAction.Remote(RemoteKey.CHANNEL_DOWN), Shortcuts.action(PcKey.PAGE_DOWN, ctx = player))
        assertEquals(KeyAction.Pass, Shortcuts.action(PcKey.PAGE_DOWN))
    }

    @Test fun otherCtrlAndAltCombinationsStayUntouched() {
        assertEquals(KeyAction.Pass, Shortcuts.action(PcKey.F, Modifiers(ctrl = true)))
        assertEquals(KeyAction.Pass, Shortcuts.action(PcKey.M, Modifiers(ctrl = true, alt = true)))
    }

    @Test fun mediaKeys() {
        assertEquals(PcKey.MEDIA_PLAY_PAUSE, Shortcuts.mediaKey(0xB3))
        assertEquals(null, Shortcuts.mediaKey(0x41))
        assertEquals(KeyAction.Remote(RemoteKey.NEXT), Shortcuts.action(PcKey.MEDIA_NEXT, ctx = typing))
        assertEquals(KeyAction.Pass, Shortcuts.action(PcKey.MEDIA_STOP))
        assertEquals(KeyAction.Remote(RemoteKey.BACK), Shortcuts.action(PcKey.MEDIA_STOP, ctx = player))
    }
}
