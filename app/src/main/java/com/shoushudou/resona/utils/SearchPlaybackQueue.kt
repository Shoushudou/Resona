package com.shoushudou.resona.utils

import com.shoushudou.resona.data.model.Song

internal object SearchPlaybackQueue {
    /** Search order takes priority; each remaining library track is appended once in library order. */
    fun build(results: List<Song>, library: List<Song>): List<Song> {
        val seen = HashSet<String>(results.size + library.size)
        return buildList(results.size + library.size) {
            results.forEach { if (seen.add(it.id)) add(it) }
            library.forEach { if (seen.add(it.id)) add(it) }
        }
    }
}
