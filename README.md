# Kotlin/Wasm WASI Echo

This project builds a Kotlin/Wasm application for the WASI environment.
It reads lines from `stdin` and prints them back to `stdout` as:

```text
Wasm received: <input>
```

## Requirements

- JDK 21
- wasmtime available in `PATH`

If `wasmtime` is not in `PATH`, you can override it with:

```bash
export WASMTIME_BIN=/absolute/path/to/wasmtime
```
NOTE: Since for now runWasm task is no configuration cache friendly, IntelliJ IDEA
may refuse to run the task with Gradle interface. Use CLI command.

NOTE: To build a project you may need Node.js-22+, because I'm using Node.js specific tasks to safely locate
.wasm files. For runtime, I'm still using wasmtime. 

## Run

From the project root:

```bash
./gradlew runWasm
```

Type lines in the terminal and press Enter to see them echoed back.

## Other things to say
- stdin is read through WASI fd_read wrapped in kotlinx-io
- I've tried to migrate to the Node.js completely, but encountered some troubles with
interactive input, so, since I have not so much time left, I've decided to leave a working wasmtime solution.
- build.gradle dependency on Node.js tasks
can be not the cleanest solution, but this approach is taken from
kotlin-wasm-wasi-template repo. At least it's still better than hardcoded sources.


