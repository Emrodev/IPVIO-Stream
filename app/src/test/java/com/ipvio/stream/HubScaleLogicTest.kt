package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Test

class HubScaleLogicTest {
    @Test fun draft_width_screen_keeps_draft_dp() = assertEquals(1f, HubScaleLogic.factor(960f / 1658f), 0.0001f)

    @Test fun fire_tv_1080p_width_scales_draft_dp_by_one_and_a_half() = assertEquals(1.5f, HubScaleLogic.factor(1440f / 1658f), 0.0001f)

    @Test fun design_scale_of_the_note_gives_about_one_point_one_seven() = assertEquals(1.174f, HubScaleLogic.factor(0.68f), 0.001f)
}
