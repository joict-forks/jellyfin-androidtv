package org.jellyfin.androidtv.ui.playback.overlay

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.time.Duration

/**
 * Decides when the "ask to skip" prompt is shown: for as long as playback is inside a segment. A dismissed prompt stays
 * hidden until playback enters another segment, or until the prompt is enabled again because the player controls closed.
 */
class SkipPrompt {
	private var segments = emptyList<OpenEndRange<Duration>>()
	private var activeSegment: OpenEndRange<Duration>? = null
	private var target by mutableStateOf<Duration?>(null)
	private var _enabled by mutableStateOf(true)

	/**
	 * Whether the prompt may be shown, false while the player controls or another panel are open.
	 */
	var enabled: Boolean
		get() = _enabled
		set(value) {
			// Closing the controls brings a dismissed prompt back
			if (value && !_enabled) target = activeSegment?.endExclusive
			_enabled = value
		}

	/**
	 * The position to skip to, or null when the prompt is hidden.
	 */
	val visibleTarget: Duration?
		get() = if (_enabled) target else null

	fun setSegments(segments: List<OpenEndRange<Duration>>) {
		this.segments = segments.sortedBy { it.start }
		activeSegment = null
		target = null
	}

	fun setPosition(position: Duration) {
		val segment = segments.lastOrNull { position in it }
		if (segment == activeSegment) return

		activeSegment = segment
		target = segment?.endExclusive
	}

	fun dismiss() {
		target = null
	}
}
