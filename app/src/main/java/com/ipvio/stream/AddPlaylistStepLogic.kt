package com.ipvio.stream

/**
 * Steps of the Add Playlist screen on TV and touch (T-140, T-376c; without Android, testable).
 * Step 1 ([Step.WAYS]) offers "Add playlist", "Restore backup" and "Continue without playlist"; [Step.MANUAL] is the manual
 * entry; [Step.RESTORE] is the choice of the restore way (Google Drive, Wi-Fi, file); [Step.DONE] says what was loaded (T-392).
 */
object AddPlaylistStepLogic {
    enum class Step { WAYS, MANUAL, RESTORE, DONE }
    enum class Back { TO_STEP_ONE, CANCEL, FINISH, NONE }

    /** An interrupted entry (its fields are filled in) opens the manual step at once. */
    fun startsManual(hasPending: Boolean): Boolean = hasPending

    /** The step the screen opens with. */
    fun start(hasPending: Boolean): Step = if (startsManual(hasPending)) Step.MANUAL else Step.WAYS

    /** What the Back key does: the manual and restore steps go back to step 1; step 1 cancels, but only when a playlist already exists; the result page is finished. */
    fun back(step: Step, canCancel: Boolean): Back = when {
        step == Step.DONE -> Back.FINISH
        step != Step.WAYS -> Back.TO_STEP_ONE
        canCancel -> Back.CANCEL
        else -> Back.NONE
    }
}
