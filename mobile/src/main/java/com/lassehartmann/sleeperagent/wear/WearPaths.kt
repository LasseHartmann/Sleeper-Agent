package com.lassehartmann.sleeperagent.wear

object WearPaths {
    const val PAUSE_MUSIC = "/pause_music"
    const val SLEEPER_STATE = "/sleeper_state"

    const val KEY_ARMED = "armed"
    const val KEY_UPDATED_AT = "updated_at"

    const val SOURCE_SLEEP = "sleep"
    const val SOURCE_TEST = "test"

    fun parseTriggerSource(payload: ByteArray): String {
        val decoded = payload.decodeToString().trim().lowercase()
        return if (decoded == SOURCE_TEST) SOURCE_TEST else SOURCE_SLEEP
    }
}
