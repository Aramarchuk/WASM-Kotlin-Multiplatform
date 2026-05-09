import kotlin.wasm.WasmImport
import kotlin.wasm.unsafe.UnsafeWasmMemoryApi
import kotlin.wasm.unsafe.withScopedMemoryAllocator
import kotlinx.io.Buffer
import kotlinx.io.RawSource
import kotlinx.io.Source
import kotlinx.io.buffered
import kotlinx.io.readLine

@OptIn(ExperimentalWasmInterop::class)
@WasmImport("wasi_snapshot_preview1", "fd_read")
private external fun readFd(
    fd: Int,
    iovsPtr: Int,
    iovsLen: Int,
    nreadPointer: Int
): Int

private const val STDIN_FILE_DESCRIPTOR = 0
private const val READ_CHUNK_SIZE_BYTES = 1024L
private const val IOVEC_SIZE_BYTES = 8
private const val IOVEC_LENGTH_OFFSET_BYTES = 4
private const val NREAD_SIZE_BYTES = 4
private const val SINGLE_IOVEC_COUNT = 1
private const val EOF_BYTES_READ = 0
private const val READ_FAILED = -1L

private class WasiStdinRawSource : RawSource {
    @OptIn(UnsafeWasmMemoryApi::class)
    override fun readAtMostTo(sink: Buffer, byteCount: Long): Long {
        if (byteCount <= 0L) {
            return 0L
        }

        val chunkSize = minOf(byteCount, READ_CHUNK_SIZE_BYTES).toInt()

        return withScopedMemoryAllocator { allocator ->
            val buffer = allocator.allocate(chunkSize)
            val iovec = allocator.allocate(IOVEC_SIZE_BYTES)
            val nread = allocator.allocate(NREAD_SIZE_BYTES)

            iovec.storeInt(buffer.address.toInt())
            (iovec + IOVEC_LENGTH_OFFSET_BYTES).storeInt(chunkSize)
            nread.storeInt(0)

            val errno = readFd(
                fd = STDIN_FILE_DESCRIPTOR,
                iovsPtr = iovec.address.toInt(),
                iovsLen = SINGLE_IOVEC_COUNT,
                nreadPointer = nread.address.toInt(),
            )
            check(errno == 0) {
                "Invalid WASI return code $errno"
            }

            val bytesRead = nread.loadInt()
            if (bytesRead == EOF_BYTES_READ) {
                return@withScopedMemoryAllocator READ_FAILED
            }

            val bytes = ByteArray(bytesRead)
            repeat(bytesRead) { index ->
                bytes[index] = (buffer + index).loadByte()
            }
            sink.write(bytes)
            bytesRead.toLong()
        }
    }

    override fun close() = Unit
}

private val stdin: Source = WasiStdinRawSource().buffered()

private fun wasiReadLn(): String? = stdin.readLine()

fun main() {
    while (true) {
        val input = wasiReadLn() ?: break
        println("Wasm received: $input")
    }
}
