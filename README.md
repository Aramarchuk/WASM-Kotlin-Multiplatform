# Kotlin/Wasm WASI Echo

This project builds a Kotlin/Wasm application for the WASI environment.
It reads lines from `stdin` and prints them back to `stdout` as:

```text
Wasm received: <input>
```

## Requirements

- JDK 21
- Wasmtime available in `PATH`

If `wasmtime` is not in `PATH`, you can override it with:

```bash
export WASMTIME_BIN=/absolute/path/to/wasmtime
```

## Run

From the project root:

```bash
./gradlew runWasm
```

Type lines in the terminal and press Enter to see them echoed back.
