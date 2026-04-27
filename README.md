CSV soubor s: `avg_ms, min_ms, max_ms, p95_ms, p99_ms, avg_fps, frames`

Oba benchmarky najednou:

```powershell
./run_benchmarks.ps1 -Squares 20000 -Warmup 5 -Measure 20

# Jen instanced
./run_benchmarks.ps1 -Squares 20000 -Scenario instanced

# Jen multi_draw (hlavni scenar pro driver overhead)
./run_benchmarks.ps1 -Squares 20000 -Scenario multi_draw

# S vsyncem (OpenGL)
./run_benchmarks.ps1 -Squares 20000 -Warmup 5 -Measure 20 -Vsync
```

Samostatne:

```powershell
# OpenGL
cd OpenGL
mvn exec:java "-Dexec.args=--squares=20000 --warmup=5 --measure=20"

# Vulkan
cd Vulkan
mvn exec:java "-Dexec.args=--squares=20000 --warmup=5 --measure=20"
```
