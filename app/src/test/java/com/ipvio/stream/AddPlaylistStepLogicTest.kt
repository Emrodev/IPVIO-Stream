package com.ipvio.stream

import com.ipvio.stream.AddPlaylistStepLogic.Back
import com.ipvio.stream.AddPlaylistStepLogic.Step
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AddPlaylistStepLogicTest {
    @Test fun interruptedEntryOpensManualStep() {
        assertTrue(AddPlaylistStepLogic.startsManual(true))
        assertFalse(AddPlaylistStepLogic.startsManual(false))
        assertEquals(Step.MANUAL, AddPlaylistStepLogic.start(true))
        assertEquals(Step.WAYS, AddPlaylistStepLogic.start(false))
    }

    @Test fun manualAndRestoreStepsGoBackToStepOne() {
        for (canCancel in listOf(false, true)) {
            assertEquals(Back.TO_STEP_ONE, AddPlaylistStepLogic.back(Step.MANUAL, canCancel))
            assertEquals(Back.TO_STEP_ONE, AddPlaylistStepLogic.back(Step.RESTORE, canCancel))
        }
    }

    @Test fun stepOneBackCancelsOnlyWithAnExistingPlaylist() {
        assertEquals(Back.CANCEL, AddPlaylistStepLogic.back(Step.WAYS, canCancel = true))
        assertEquals(Back.NONE, AddPlaylistStepLogic.back(Step.WAYS, canCancel = false))
    }

    @Test fun theResultPageIsFinishedByBack() {
        assertEquals(Back.FINISH, AddPlaylistStepLogic.back(Step.DONE, true))
        assertEquals(Back.FINISH, AddPlaylistStepLogic.back(Step.DONE, false))
    }
}
