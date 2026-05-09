Task #1
Objective: Create a Kotlin project that compiles to a WebAssembly binary targeting the WASI (WebAssembly System Interface) environment.

Requirements:

Compilation: The project must use the Kotlin/Wasm compiler to produce a .wasm binary.

Logic: Upon execution, the program must enter a loop that reads text input from stdin.

Feedback: For every line received, the program should print the value back to stdout with a prefix (e.g., Wasm received: [input]).

Automation: Provide a Gradle task (e.g., ./gradlew runWasm) that:

Compiles the code.

Executes the binary using a non-browser runtime (e.g., Wasmtime, Wasmer, or Node.js).

Version Control: The project must be a Git repository. We encourage frequent, atomic commits to see your iterative process.

Evaluation Criteria:

Correct configuration of the kotlin("multiplatform") plugin for Wasm/WASI.

Handling of basic I/O in a sandboxed environment.