/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.ai.edge.gallery.data

import java.io.EOFException
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption

internal object LocalModelImport {
  // Gallery appends an underscore and a number to disambiguate a storage name on collision.
  private val medGemma = Regex("""medgemma-2-e4b-it(?:_\d+)?\.litertlm""", RegexOption.IGNORE_CASE)

  fun isMedGemma(fileName: String) = medGemma.matches(fileName)

  fun copy(input: InputStream, output: OutputStream, expected: Long, onBytes: (Long) -> Unit): Long {
    val buffer = ByteArray(256 * 1024)
    var total = 0L
    while (true) {
      val count = input.read(buffer)
      if (count < 0) break
      output.write(buffer, 0, count)
      total += count
      onBytes(total)
    }
    if (total == 0L || (expected > 0 && total != expected)) {
      throw EOFException("Model size mismatch")
    }
    return total
  }

  fun install(input: InputStream, dest: File, expected: Long, onBytes: (Long) -> Unit): Long {
    val dir = requireNotNull(dest.parentFile)
    if (!dir.isDirectory && !dir.mkdirs() && !dir.isDirectory) throw IOException("Storage unavailable")
    val stage = File.createTempFile(".import-", ".part", dir)
    try {
      val size = stage.outputStream().use { out -> copy(input, out, expected, onBytes) }
      Files.move(stage.toPath(), dest.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
      return size
    } finally {
      stage.delete()
    }
  }
}
