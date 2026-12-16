package com.lassehartmann.sleeperagent.health

object SleepTransitionLogic {
    /**
     * Fires only when monitoring is armed and the user transitions from a non-asleep state
     * into asleep, preventing repeated pause broadcasts while already sleeping.
     */
    fun shouldTriggerPause(
        isArmed: Boolean,
        previousWasAsleep: Boolean,
        isNowAsleep: Boolean,
    ): Boolean = isArmed && isNowAsleep && !previousWasAsleep
}
