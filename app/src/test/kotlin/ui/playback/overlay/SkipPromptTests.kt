package org.jellyfin.androidtv.ui.playback.overlay

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.seconds

class SkipPromptTests : FunSpec({
	fun prompt() = SkipPrompt().apply { setSegments(listOf(100.seconds..<120.seconds, 10.seconds..<70.seconds)) }

	test("SkipPrompt is shown for the whole segment only") {
		val prompt = prompt()
		prompt.setPosition(9.seconds)
		prompt.visibleTarget shouldBe null
		for (position in listOf(10, 30, 69)) {
			prompt.setPosition(position.seconds)
			prompt.visibleTarget shouldBe 70.seconds
		}
		prompt.setPosition(70.seconds)
		prompt.visibleTarget shouldBe null
	}

	test("SkipPrompt is shown when seeking into the middle of a segment") {
		val prompt = prompt()
		prompt.setPosition(110.seconds)
		prompt.visibleTarget shouldBe 120.seconds
	}

	test("SkipPrompt stays dismissed until the next segment") {
		val prompt = prompt()
		prompt.setPosition(20.seconds)
		prompt.dismiss()
		prompt.setPosition(30.seconds)
		prompt.visibleTarget shouldBe null
		prompt.setPosition(100.seconds)
		prompt.visibleTarget shouldBe 120.seconds
	}

	test("SkipPrompt comes back after opening and closing the controls") {
		val prompt = prompt()
		prompt.setPosition(20.seconds)
		prompt.dismiss()
		prompt.enabled = false
		prompt.visibleTarget shouldBe null
		prompt.enabled = true
		prompt.visibleTarget shouldBe 70.seconds
	}

	test("SkipPrompt does not come back when it was already enabled") {
		val prompt = prompt()
		prompt.setPosition(20.seconds)
		prompt.dismiss()
		prompt.enabled = true
		prompt.visibleTarget shouldBe null
	}

	test("SkipPrompt does not come back outside a segment") {
		val prompt = prompt()
		prompt.setPosition(20.seconds)
		prompt.enabled = false
		prompt.setPosition(80.seconds)
		prompt.enabled = true
		prompt.visibleTarget shouldBe null
	}
})
