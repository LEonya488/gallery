package com.google.ai.edge.gallery.data

import java.io.EOFException
import java.io.InputStream
import java.io.OutputStream
import java.util.concurrent.CancellationException
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class LocalModelImportTest {
  @get:Rule val folder = TemporaryFolder()

  @Test fun streamsPastFourGiBWith64BitProgress() {
    val size = 4_692_606_976L
    var remaining = size
    var written = 0L
    var progress = 0L
    // Exercise every loop iteration without allocating a multi-gigabyte test fixture.
    val input = object : InputStream() {
      override fun read(): Int = error("Expected buffered copy")
      override fun read(buf: ByteArray, offset: Int, length: Int): Int {
        if (remaining == 0L) return -1
        val count = minOf(remaining, length.toLong()).toInt()
        remaining -= count
        return count
      }
    }
    val output = object : OutputStream() {
      override fun write(value: Int) = error("Expected buffered copy")
      override fun write(buf: ByteArray, offset: Int, length: Int) { written += length }
    }
    assertEquals(size, LocalModelImport.copy(input, output, size) { progress = it })
    assertEquals(size, progress)
    assertEquals(size, written)
  }

  @Test fun truncatedReplacementPreservesExistingModel() {
    val dest = folder.newFile("example.litertlm").apply { writeText("original") }
    assertThrows(EOFException::class.java) {
      LocalModelImport.install("short".byteInputStream(), dest, 10L) {}
    }
    assertEquals("original", dest.readText())
    assertEquals(listOf(dest.name), folder.root.list()!!.toList())
  }

  @Test fun cancelledImportCleansUpTemporaryFile() {
    val dest = folder.root.resolve("example.litertlm")
    assertThrows(CancellationException::class.java) {
      LocalModelImport.install("test".byteInputStream(), dest, 4L) { throw CancellationException() }
    }
    assertTrue(folder.root.list()!!.isEmpty())
  }

  @Test fun acceptsUnknownProviderSizeAndRejectsEmptyFile() {
    val dest = folder.root.resolve("example.litertlm")
    assertEquals(7L, LocalModelImport.install("example".byteInputStream(), dest, -1L) {})
    assertThrows(EOFException::class.java) {
      LocalModelImport.install("".byteInputStream(), dest, 0L) {}
    }
    assertEquals("example", dest.readText())
  }

  @Test fun cpuProfileMatchesPortableBundleAndGalleryCollisionSuffix() {
    assertTrue(LocalModelImport.isMedGemma("medgemma-2-e4b-it.litertlm"))
    assertTrue(LocalModelImport.isMedGemma("medgemma-2-e4b-it_2.litertlm"))
    assertFalse(LocalModelImport.isMedGemma("medgemma-2-e4b-it_Google_Tensor_G6.litertlm"))
  }
}
