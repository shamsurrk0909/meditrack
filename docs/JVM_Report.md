# JVM Report

## Class Loader
Classes are loaded when first needed. The loaders form a hierarchy: bootstrap (core `java.base` classes), platform (other JDK modules) and application (the classpath). A loader first asks its parent (parent delegation), so user code cannot replace `java.lang.String`.

Loading is followed by linking (verify bytecode, prepare static fields with default values, resolve references) and initialization (run static initializers and static blocks, as in `Constants`).

## Runtime Data Areas
| Area | Shared? | Holds |
|---|---|---|
| Heap | All threads | Objects and arrays; reclaimed by the garbage collector |
| Method Area | All threads | Class metadata, constant pool, method code (HotSpot: Metaspace) |
| Stack | Per thread | One frame per method call: local variables and operand stack |
| PC Register | Per thread | Address of the current bytecode instruction |
| Native Method Stack | Per thread | State for native calls |

In `Patient p = new Patient(...)` inside a method, the reference `p` is in the stack frame and the object is on the heap. Deep recursion causes `StackOverflowError`; too many live objects cause `OutOfMemoryError`.

## Execution Engine
It runs the bytecode, using an interpreter, the JIT compiler and the garbage collector.

## JIT Compiler vs Interpreter
The interpreter executes bytecode one instruction at a time: it starts quickly but is slower for repeated code. The JIT compiler turns frequently run ("hot") methods and loops into native machine code, using runtime profiling to optimize them (for example by inlining). HotSpot combines both in tiered compilation: C1 compiles quickly, C2 optimizes more heavily.

## Write Once, Run Anywhere
`javac` produces platform-independent bytecode. Each operating system and CPU has its own JVM that executes it, so the same `.class` files run everywhere, provided the JVM version is new enough and the code avoids platform-specific paths or native libraries.
