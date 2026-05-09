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

private class WasiStdinRawSource : RawSource {
    @OptIn(UnsafeWasmMemoryApi::class)
    override fun readAtMostTo(sink: Buffer, byteCount: Long): Long {
        if (byteCount <= 0L) {
            return 0L
        }

        val chunkSize = minOf(byteCount, 1024L).toInt()

        return withScopedMemoryAllocator { allocator ->
            val buffer = allocator.allocate(chunkSize)
            val iovec = allocator.allocate(8)
            val nread = allocator.allocate(4)

            iovec.storeInt(buffer.address.toInt())
            (iovec + 4).storeInt(chunkSize)
            nread.storeInt(0)

            val errno = readFd(
                fd = 0,
                iovsPtr = iovec.address.toInt(),
                iovsLen = 1,
                nreadPointer = nread.address.toInt(),
            )
            check(errno == 0) {
                "Invalid WASI return code $errno"
            }

            val bytesRead = nread.loadInt()
            if (bytesRead == 0) {
                return@withScopedMemoryAllocator -1L
            }

            val bytes = ByteArray(bytesRead)
            repeat(bytesRead) { index ->
                bytes[index] = (buffer + index).loadByte()
            }
            sink.write(bytes)
            bytesRead.toLong()
        }
    }

    override fun close() {
    }
}

private val stdin: Source = WasiStdinRawSource().buffered()

private fun wasiReadLn(): String? = stdin.readLine()

fun main() {
    while(true) {
        val input = wasiReadLn() ?: break
        println("Wasm received: $input")
    }
}
