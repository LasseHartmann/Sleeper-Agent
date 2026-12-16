package com.lassehartmann.sleeperagent.health

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SleepTransitionLogicTest {

    @Test
    fun triggersOnlyOnTransitionIntoAsleepWhenArmed() {
        assertTrue(
            SleepTransitionLogic.shouldTriggerPause(
                isArmed = true,
                previousWasAsleep = false,
                isNowAsleep = true,
            ),
        )
    }

    @Test
    fun ignoresRepeatedAsleepEventsWhileAlreadyAsleep() {
        assertFalse(
            SleepTransitionLogic.shouldTriggerPause(
                isArmed = true,
                previousWasAsleep = true,
                isNowAsleep = true,
            ),
        )
    }

    @Test
    fun ignoresAsleepWhenDisarmed() {
        assertFalse(
            SleepTransitionLogic.shouldTriggerPause(
                isArmed = false,
                previousWasAsleep = false,
                isNowAsleep = true,
            ),
        )
    }

    @Test
    fun ignoresNonAsleepStates() {
        assertFalse(
            SleepTransitionLogic.shouldTriggerPause(
                isArmed = true,
                previousWasAsleep = true,
                isNowAsleep = false,
            ),
        )
        assertFalse(
            SleepTransitionLogic.shouldTriggerPause(
                isArmed = true,
                previousWasAsleep = false,
                isNowAsleep = false,
            ),
        )
    }
}
