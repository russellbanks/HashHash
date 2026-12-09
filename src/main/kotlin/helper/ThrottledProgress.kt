/**

HashHash
Copyright (C) 2024 Russell Banks

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.

You should have received a copy of the GNU General Public License
along with this program.  If not, see <https://www.gnu.org/licenses/>.

 */

package helper

/**
 * Reports progress through [totalBytes] to [onProgress], but only once it has moved on by at least [step] since the
 * last report. Each report updates UI state, so this caps the updates for a large file instead of sending one per
 * read.
 */
class ThrottledProgress(
    private val totalBytes: Long,
    private val step: Float = DEFAULT_STEP,
    private val onProgress: (Float) -> Unit
) {
    private var bytesDone = 0L
    private var lastReported = 0f

    fun advance(bytes: Int) {
        bytesDone += bytes
        // The file can grow while it is read, so don't go past 100%
        val progress = if (totalBytes > 0) (bytesDone.toFloat() / totalBytes).coerceAtMost(1f) else 1f
        if (progress - lastReported >= step) {
            lastReported = progress
            onProgress(progress)
        }
    }

    fun complete() {
        if (lastReported < 1f) {
            lastReported = 1f
            onProgress(1f)
        }
    }

    private companion object {
        /** Report every 0.1%, so at most 1,000 updates per file. */
        const val DEFAULT_STEP = 0.001f
    }
}
