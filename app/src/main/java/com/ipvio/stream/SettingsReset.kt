package com.ipvio.stream

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper

/**
 * Resets settings to their defaults, either for one settings tab or for all of them.
 * Only preferences are reset. Playlists, favorites, history, saved positions, API keys, the parental PIN,
 * the custom XMLTV address and the reminder list stay as they are.
 * Which keys belong to which tab is defined in [SettingsResetLogic].
 */
object SettingsReset {
    private const val DEFAULT_REMINDER_LEAD_MIN = 5

    /** Resets only the settings of one tab (tab ids: see [SettingsResetLogic]). Other tabs are not touched. */
    fun page(ctx: Context, page: Int) {
        if (!SettingsResetLogic.hasReset(page)) return
        AppSettings.resetKeys(ctx, SettingsResetLogic.appSettingsKeys(page))
        General.resetKeys(ctx, SettingsResetLogic.generalKeys(page))
        // Settings of this tab that live in their own stores
        when (page) {
            // S14-05: without its key the background falls back to the one of old installs; "Reset" means the default one
            SettingsResetLogic.DESIGN -> AppSettings.setLook(ctx, Look.accentIdx, Look.custom, Look.DEFAULT_BG, Look.motionChoice, Look.uiScale, Look.custom2)
            SettingsResetLogic.GENERAL -> resetPhoneOrientation(ctx)
            SettingsResetLogic.VIEW -> {
                BrowsePrefs.set(ctx, true)
                CatPrefs.set(ctx, true)
            }
            SettingsResetLogic.MENU -> SidebarPrefs.set(ctx, SidebarPrefs.LEFT, false)
            SettingsResetLogic.HOME -> HomeLayout.reset(ctx)
            SettingsResetLogic.PLAYER -> {
                DualPrefs.init(ctx)
                DualPrefs.set(ctx, split = 0, size = 1, corner = 0)
                PlaybackPrefs.init(ctx)
                PlaybackPrefs.setQuality(ctx, QualityLogic.AUTO)
                PlaybackPrefs.setFallback(ctx, true)
                PlaybackPrefs.setProbe(ctx, true)
                PlaybackPrefs.setTunneling(ctx, false)
                // T-222: playback tuning back to the defaults (the old behaviour)
                PlaybackPrefs.setRetryLevel(ctx, PlaybackTuningLogic.NORMAL)
                PlaybackPrefs.setLiveFallback(ctx, false)
                PlaybackPrefs.setSoundMode(ctx, SoundModeLogic.AUTO)   // T-379c
                PlaybackPrefs.setFpsAlways(ctx, false)   // T-379f
                PlaybackPrefs.setHomePreview(ctx, PlaybackPrefs.homePreviewDefault(ctx)) // T-307g: off on a weak device
                DeadLinks.setHide(ctx, false)
            }
            SettingsResetLogic.GENRES -> {
                IgnoredGroups.init(ctx)
                IgnoredGroups.clear(ctx)
                // Everything on again (maintainer, 23 Nov 2026): the categories hidden in the categories view and every
                // content language too. Before, only the ignored groups were cleared, so hidden categories and switched-off
                // languages stayed off and the reset looked like it did nothing. Private categories stay private.
                HiddenCats.showAll(ctx)
                SmartCatSettings.reset(ctx)   // T-276d: off again, the loaded lists stay
                SmartCatFetch.restart(ctx)
                LangFilter.init(ctx)
                if (LangFilter.hidden.isNotEmpty()) LangFilter.setAndApply(ctx, emptySet())
            }
            SettingsResetLogic.LIVE -> {
                LiveSettings.init(ctx)
                LiveSettings.setTimeshift(ctx, false)
                LiveSettings.setBufferMb(ctx, 512)
                LiveSettings.setRecDir(ctx, 0)
                LiveSettings.setRecPad(ctx, 3)
                LiveSettings.setUpIsNext(ctx, false)
                LiveSettings.setGenres(ctx, true)
                LiveSettings.setGuidePreview(ctx, false)
                Reminders.setLead(ctx, DEFAULT_REMINDER_LEAD_MIN)
                PlayerButtonPrefs.reset(ctx)
            }
        }
    }

    /**
     * Resets every settings tab. Runs the reset of each tab first, then clears what is left in the two
     * settings files (for example the playlist refresh plan). The parental PIN and the search history are kept.
     */
    fun all(ctx: Context) {
        for (p in SettingsResetLogic.RESETTABLE) page(ctx, p)
        AppSettings.resetAll(ctx)
        General.resetAll(ctx)
        SportHubPrefs.resetLayout(ctx)   // T-404: order, parts and size of the Sports Hub
    }

    /** Phones and tablets: back to the default (landscape). Does nothing on TV devices. */
    private fun resetPhoneOrientation(ctx: Context) {
        val activity = generateSequence<Context>(ctx) { (it as? ContextWrapper)?.baseContext }
            .filterIsInstance<Activity>().firstOrNull() ?: return
        if (MobilePrefs.isMobile(activity)) MobilePrefs.set(activity, true)
    }
}
