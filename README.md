# Kotlin/Wasm WASI Echo

This project builds a Kotlin/Wasm application for the WASI environment.
It reads lines from `stdin` and prints them back to `stdout` as:

```text
Wasm received: <input>
```

## Requirements

- JDK 21
- Node.js 22+ for the Kotlin/Wasm WASI Gradle environment
- wasmtime available in `PATH`

If `wasmtime` is not in `PATH`, you can override it with:

```bash
export WASMTIME_BIN=/absolute/path/to/wasmtime
```
NOTE: For me, IntelliJ IDEA Gradle module refused to locate wasmtime binary, so I had to write it down
directly to Run Configuration through UI. I don't know the reason, and hope that for you
good old export will work fine.

## Run

From the project root:

```bash
./gradlew runWasm
```

Type lines in the terminal and press Enter to see them echoed back.

## Other things to say
- stdin is read through WASI fd_read wrapped in kotlinx-io
- `runWasm` resolves the `.wasm` binary from the declared outputs of the optimized Wasm compilation task and runs it with wasmtime
