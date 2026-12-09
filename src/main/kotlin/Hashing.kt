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

import com.appmattus.crypto.Algorithm
import helper.ThrottledProgress
import io.klogging.Klogging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream

object Hashing : Klogging {
    private const val READ_BUFFER_SIZE = 32_768

    /**
     * Hashes the file with [algorithm], reporting progress from 0 to 1 to [hashProgressCallback]. Progress is
     * throttled by [ThrottledProgress], so there are at most about a thousand reports however large the file is.
     */
    suspend fun File.hash(
        algorithm: Algorithm,
        hashProgressCallback: (Float) -> Unit = {}
    ): String = withContext(Dispatchers.IO) {
        val digest = algorithm.createDigest()
        val progress = ThrottledProgress(totalBytes = length(), onProgress = hashProgressCallback)
        hashProgressCallback(0f)
        FileInputStream(this@hash).use { input ->
            val buffer = ByteArray(READ_BUFFER_SIZE)
            while (true) {
                ensureActive()
                val bytesCount = input.read(buffer)
                if (bytesCount == -1) break
                digest.update(buffer, 0, bytesCount)
                progress.advance(bytesCount)
            }
        }
        progress.complete()
        buildHash(digest.digest())
    }

    fun String.hash(algorithm: Algorithm) = buildHash(algorithm.hash(this))

    private fun buildHash(bytes: ByteArray) = buildString {
        bytes.forEach { byte ->
            append(((byte.toInt() and 255) + 256).toString(radix = 16).substring(startIndex = 1))
        }
    }

    suspend fun catchFileHashingExceptions(exceptionCallback: (Exception) -> Unit = {}, block: suspend () -> Unit) {
        try {
            withContext(Dispatchers.IO) { block() }
        } catch (_: CancellationException) {
            // Cancellations are intended
        } catch (exception: Exception) {
            exceptionCallback(exception)
            withContext(Dispatchers.Default) { logger.error(exception.localizedMessage, exception) }
        }
    }
}
