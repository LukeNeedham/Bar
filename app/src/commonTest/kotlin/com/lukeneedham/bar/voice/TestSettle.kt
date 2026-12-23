package com.lukeneedham.bar.voice

import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent

/**
 * Runs everything that is waiting in the test, background scope included, as `advanceUntilIdle()` did before the coroutines test library
 * left work of `backgroundScope` alone: it stops as soon as only background work is left, and the controllers of these tests run in the
 * background scope, so nothing they were asked would ever happen. The hour is far more than any delay of the code that is tested.
 */
internal fun TestScope.settle() {
    runCurrent()
    advanceTimeBy(60 * 60 * 1000L)
    runCurrent()
}
