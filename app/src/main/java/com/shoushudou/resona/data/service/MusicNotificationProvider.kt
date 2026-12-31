package com.shoushudou.resona.data.service

object MusicNotificationProvider {
    const val CUSTOM_COMMAND_CLOSE_PLAYER = "com.shoushudou.resona.CLOSE_PLAYER"
    const val CUSTOM_COMMAND_TOGGLE_SHUFFLE = "com.shoushudou.resona.TOGGLE_SHUFFLE"
    const val CUSTOM_COMMAND_SHUFFLE_ON = "com.shoushudou.resona.SHUFFLE_ON"
    const val CUSTOM_COMMAND_SHUFFLE_OFF = "com.shoushudou.resona.SHUFFLE_OFF"
    const val CUSTOM_COMMAND_SET_SHUFFLE_STATE = "com.shoushudou.resona.SET_SHUFFLE_STATE"
    /**
     * Asks for the session's shuffle state, which comes back as [EXTRA_SHUFFLE_ENABLED] once the
     * saved queue is restored, with the queue in the order it plays in.
     */
    const val CUSTOM_COMMAND_GET_SHUFFLE_STATE = "com.shoushudou.resona.GET_SHUFFLE_STATE"
    const val EXTRA_SHUFFLE_ENABLED = "com.shoushudou.resona.extra.SHUFFLE_ENABLED"
    /**
     * With [CUSTOM_COMMAND_SET_SHUFFLE_STATE] to the app: the queue is already in the order this
     * state stands for, so only the state shown changes.
     */
    const val EXTRA_SHUFFLE_APPLIED = "com.shoushudou.resona.extra.SHUFFLE_APPLIED"
    const val CUSTOM_COMMAND_CYCLE_REPEAT_MODE = "com.shoushudou.resona.CYCLE_REPEAT"
    const val CUSTOM_COMMAND_LIKE = "com.shoushudou.resona.LIKE"
    const val CUSTOM_COMMAND_SET_FAVORITE_STATE = "com.shoushudou.resona.SET_FAVORITE_STATE"
    const val EXTRA_FAVORITE_ENABLED = "com.shoushudou.resona.extra.FAVORITE_ENABLED"
    const val CUSTOM_COMMAND_COUNTED_PLAY = "com.shoushudou.resona.COUNTED_PLAY"
    const val CUSTOM_COMMAND_CANCEL_COUNTED_PLAY = "com.shoushudou.resona.CANCEL_COUNTED_PLAY"
    const val CUSTOM_COMMAND_SET_SLEEP_TIMER_DURATION = "com.shoushudou.resona.SET_SLEEP_TIMER_DURATION"
    const val CUSTOM_COMMAND_SET_SLEEP_TIMER_END_OF_TRACK = "com.shoushudou.resona.SET_SLEEP_TIMER_END_OF_TRACK"
    const val CUSTOM_COMMAND_CANCEL_SLEEP_TIMER = "com.shoushudou.resona.CANCEL_SLEEP_TIMER"
    const val EXTRA_SLEEP_TIMER_MINUTES = "com.shoushudou.resona.extra.SLEEP_TIMER_MINUTES"
    const val EXTRA_END_OF_TRACK_ENABLED = "com.shoushudou.resona.extra.END_OF_TRACK_ENABLED"
    /** Runs the [SleepTimerCommands] action in [EXTRA_SLEEP_TIMER_COMMAND] with [SleepTimerCommands.EXTRA_MINUTES]. */
    const val CUSTOM_COMMAND_SLEEP_TIMER_CONTROL = "com.shoushudou.resona.SLEEP_TIMER_CONTROL"
    const val EXTRA_SLEEP_TIMER_COMMAND = "com.shoushudou.resona.extra.SLEEP_TIMER_COMMAND"
    /** Gives the song [EXTRA_SONG_ID] its own speed [EXTRA_SONG_PLAYBACK_SPEED], or drops it when absent. */
    const val CUSTOM_COMMAND_SET_SONG_PLAYBACK_SPEED = "com.shoushudou.resona.SET_SONG_PLAYBACK_SPEED"
    /**
     * Pushes the service's active per-song speed override back to the app's own controller:
     * [EXTRA_SONG_ID] with [EXTRA_SONG_PLAYBACK_SPEED]. The id alone means the user turned that
     * song's speed off, and nothing at all that no song with its own speed plays now.
     */
    const val CUSTOM_COMMAND_SYNC_SONG_PLAYBACK_SPEED = "com.shoushudou.resona.SYNC_SONG_PLAYBACK_SPEED"
    const val EXTRA_SONG_ID = "com.shoushudou.resona.extra.SONG_ID"
    const val EXTRA_SONG_PLAYBACK_SPEED = "com.shoushudou.resona.extra.SONG_PLAYBACK_SPEED"
    /** Optional default speed applied atomically when dropping a per-song speed override. */
    const val EXTRA_DEFAULT_PLAYBACK_SPEED = "com.shoushudou.resona.extra.DEFAULT_PLAYBACK_SPEED"
}
