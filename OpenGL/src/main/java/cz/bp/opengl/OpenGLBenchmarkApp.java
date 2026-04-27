package cz.bp.opengl;

import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.opengl.GL;

import java.io.IOException;
import java.nio.FloatBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL33C.*;
import static org.lwjgl.system.MemoryUtil.NULL;

public final class OpenGLBenchmarkApp {
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss", Locale.ROOT);

    private static final class Config {
        int width = 1280;
        int height = 720;
        int squares = 15000;
        int warmupSeconds = 5;
        int measureSeconds = 20;
        boolean vsync = false;
        float squareSize = 6.0f;
        String scenario = "instanced"; // "instanced" nebo "multi_draw"

        static Config fromArgs(String[] args) {
            Config c = new Config();
            for (String arg : args) {
                if (arg.startsWith("--width=")) c.width = Integer.parseInt(arg.substring(8));
                else if (arg.startsWith("--height=")) c.height = Integer.parseInt(arg.substring(9));
                else if (arg.startsWith("--squares=")) c.squares = Integer.parseInt(arg.substring(10));
                else if (arg.startsWith("--warmup=")) c.warmupSeconds = Integer.parseInt(arg.substring(9));
                else if (arg.startsWith("--measure=")) c.measureSeconds = Integer.parseInt(arg.substring(10));
                else if (arg.startsWith("--squareSize=")) c.squareSize = Float.parseFloat(arg.substring(13));
                else if (arg.equals("--vsync")) c.vsync = true;
                else if (arg.startsWith("--scenario=")) {
                    String s = arg.substring(11);
                    if (!s.equals("instanced") && !s.equals("multi_draw")) {
                        throw new IllegalArgumentException("Neznamy scenar: '" + s + "'. Povolene hodnoty: instanced, multi_draw");
                    }
                    c.scenario = s;
                }
            }
            return c;
        }
    }

    private static final class World {
        final float[] x;
        final float[] y;
        final float[] speed;

        World(int count, int width, int height) {
            x = new float[count];
            y = new float[count];
            speed = new float[count];
            Random random = new Random(42L);
            for (int i = 0; i < count; i++) {
                x[i] = random.nextFloat() * width;
                y[i] = random.nextFloat() * height;
                speed[i] = 40.0f + random.nextFloat() * 260.0f;
            }
        }

        void update(float dt, int width, int height) {
            for (int i = 0; i < y.length; i++) {
                y[i] -= speed[i] * dt;
                if (y[i] < -16.0f) {
                    y[i] = height + 8.0f;
                }
                if (x[i] < -16.0f || x[i] > width + 16.0f) {
                    x[i] = Math.max(0.0f, Math.min(width, x[i]));
                }
            }
        }
    }

    private static final class Stats {
        private double[] frameMs = new double[16_384];
        private int size = 0;

        void add(double valueMs) {
            if (size == frameMs.length) {
                frameMs = Arrays.copyOf(frameMs, frameMs.length * 2);
            }
            frameMs[size++] = valueMs;
        }

        double avgMs() {
            double sum = 0.0;
            for (int i = 0; i < size; i++) sum += frameMs[i];
            return size == 0 ? 0.0 : sum / size;
        }

        double minMs() {
            double m = Double.POSITIVE_INFINITY;
            for (int i = 0; i < size; i++) m = Math.min(m, frameMs[i]);
            return size == 0 ? 0.0 : m;
        }

        double maxMs() {
            double m = Double.NEGATIVE_INFINITY;
            for (int i = 0; i < size; i++) m = Math.max(m, frameMs[i]);
            return size == 0 ? 0.0 : m;
        }

        double percentile(double p) {
            if (size == 0) return 0.0;
            double[] copy = Arrays.copyOf(frameMs, size);
            Arrays.sort(copy);
            int idx = (int) Math.ceil((p / 100.0) * copy.length) - 1;
            idx = Math.max(0, Math.min(copy.length - 1, idx));
            return copy[idx];
        }

        int frames() {
            return size;
        }
    }

    public static void main(String[] args) throws IOException {
        Config cfg = Config.fromArgs(args);

        GLFWErrorCallback.createPrint(System.err).set();
        if (!glfwInit()) {
            throw new IllegalStateException("GLFW init failed");
        }

        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);

        long window = glfwCreateWindow(cfg.width, cfg.height,
                "OpenGL Falling Squares Benchmark", NULL, NULL);
        if (window == NULL) {
            glfwTerminate();
            throw new IllegalStateException("Window creation failed");
        }

        glfwMakeContextCurrent(window);
        glfwSwapInterval(cfg.vsync ? 1 : 0);
        glfwShowWindow(window);
        GL.createCapabilities();

        int program = createProgram(VS_SRC, FS_SRC);
        int vao = glGenVertexArrays();
        glBindVertexArray(vao);

        int quadVbo = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, quadVbo);
        FloatBuffer quadData = BufferUtils.createFloatBuffer(12);
        quadData.put(-0.5f).put(-0.5f);
        quadData.put(0.5f).put(-0.5f);
        quadData.put(0.5f).put(0.5f);
        quadData.put(-0.5f).put(0.5f);
        quadData.put(-0.5f).put(-0.5f);
        quadData.put(0.5f).put(0.5f);
        quadData.flip();
        glBufferData(GL_ARRAY_BUFFER, quadData, GL_STATIC_DRAW);
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(0, 2, GL_FLOAT, false, 2 * Float.BYTES, 0);

        int instanceVbo = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, instanceVbo);
        glBufferData(GL_ARRAY_BUFFER, (long) cfg.squares * 2L * Float.BYTES, GL_STREAM_DRAW);
        glEnableVertexAttribArray(1);
        glVertexAttribPointer(1, 2, GL_FLOAT, false, 2 * Float.BYTES, 0);
        glVertexAttribDivisor(1, 1);

        int uResolution = glGetUniformLocation(program, "uResolution");
        int uSquareSize = glGetUniformLocation(program, "uSquareSize");
        int uOffset = glGetUniformLocation(program, "uOffset");

        // Nastav výchozí uOffset na (0,0) – pro instanced scénář se nepoužije
        glUseProgram(program);
        glUniform2f(uOffset, 0.0f, 0.0f);

        if ("multi_draw".equals(cfg.scenario)) {
            // V multi_draw chceme aOffset = (0,0) vždy – instance divisor na 0 způsobí
            // čtení stále prvního prvku instanceVbo, který inicializujeme na (0,0)
            glBindBuffer(GL_ARRAY_BUFFER, instanceVbo);
            FloatBuffer zeros = BufferUtils.createFloatBuffer(2);
            zeros.put(0.0f).put(0.0f).flip();
            glBufferData(GL_ARRAY_BUFFER, zeros, GL_STATIC_DRAW);
            glVertexAttribDivisor(1, 0); // vertex-rate: stejná hodnota pro každý vertex
        }

        World world = new World(cfg.squares, cfg.width, cfg.height);
        FloatBuffer instanceData = BufferUtils.createFloatBuffer(cfg.squares * 2);

        glViewport(0, 0, cfg.width, cfg.height);
        glEnable(GL_FRAMEBUFFER_SRGB);
        glClearColor(0.02f, 0.05f, 0.02f, 1.0f);

        double warmupEnd = glfwGetTime() + cfg.warmupSeconds;
        double measureEnd = warmupEnd + cfg.measureSeconds;
        double last = glfwGetTime();
        Stats stats = new Stats();

        while (!glfwWindowShouldClose(window)) {
            double now = glfwGetTime();
            float dt = (float) (now - last);
            last = now;

            glfwPollEvents();
            if (glfwGetKey(window, GLFW_KEY_ESCAPE) == GLFW_PRESS) {
                glfwSetWindowShouldClose(window, true);
            }

            double frameStart = glfwGetTime();

            world.update(dt, cfg.width, cfg.height);

            glClear(GL_COLOR_BUFFER_BIT);
            glUseProgram(program);
            glUniform2f(uResolution, cfg.width, cfg.height);
            glUniform1f(uSquareSize, cfg.squareSize);
            glBindVertexArray(vao);

            if ("multi_draw".equals(cfg.scenario)) {
                // Každý čtverec = samostatný draw call se svou pozicí jako uniform
                for (int i = 0; i < cfg.squares; i++) {
                    glUniform2f(uOffset, world.x[i], world.y[i]);
                    glDrawArrays(GL_TRIANGLES, 0, 6);
                }
            } else {
                // Instanced: jeden draw call
                instanceData.clear();
                for (int i = 0; i < cfg.squares; i++) {
                    instanceData.put(world.x[i]).put(world.y[i]);
                }
                instanceData.flip();
                glBindBuffer(GL_ARRAY_BUFFER, instanceVbo);
                glBufferSubData(GL_ARRAY_BUFFER, 0, instanceData);
                glDrawArraysInstanced(GL_TRIANGLES, 0, 6, cfg.squares);
            }
            glfwSwapBuffers(window);

            double frameEnd = glfwGetTime();

            if (now > warmupEnd && now <= measureEnd) {
                stats.add((frameEnd - frameStart) * 1000.0);
            }
            if (now > measureEnd) {
                glfwSetWindowShouldClose(window, true);
            }
        }

        writeCsv(cfg, stats);

        System.out.printf(Locale.ROOT,
            "OpenGL benchmark (%s) hotovo. Squares=%d, Frames=%d, avg=%.3f ms, p95=%.3f ms, fps=%.1f%n",
                cfg.scenario,
                cfg.squares,
                stats.frames(),
                stats.avgMs(),
                stats.percentile(95.0),
                stats.avgMs() > 0.0 ? 1000.0 / stats.avgMs() : 0.0
        );

        glDeleteBuffers(quadVbo);
        glDeleteBuffers(instanceVbo);
        glDeleteVertexArrays(vao);
        glDeleteProgram(program);
        glfwDestroyWindow(window);
        glfwTerminate();
    }

    private static void writeCsv(Config cfg, Stats stats) throws IOException {
        String fileName = "opengl_" + LocalDateTime.now().format(TS) + ".csv";
        Path output = Path.of("results", fileName);
        Files.createDirectories(output.getParent());
        StringBuilder sb = new StringBuilder();
                sb.append("api,scenario,squares,warmup_s,measure_s,avg_ms,min_ms,max_ms,p95_ms,p99_ms,avg_fps,frames\n");
        sb.append("OpenGL")
                    .append(',').append(cfg.scenario)
          .append(',').append(cfg.squares)
          .append(',').append(cfg.warmupSeconds)
          .append(',').append(cfg.measureSeconds)
          .append(',').append(format(stats.avgMs()))
          .append(',').append(format(stats.minMs()))
          .append(',').append(format(stats.maxMs()))
          .append(',').append(format(stats.percentile(95.0)))
          .append(',').append(format(stats.percentile(99.0)))
          .append(',').append(format(stats.avgMs() > 0.0 ? 1000.0 / stats.avgMs() : 0.0))
          .append(',').append(stats.frames())
          .append('\n');
        Files.writeString(output, sb.toString());
    }

    private static String format(double v) {
        return String.format(Locale.ROOT, "%.4f", v);
    }

    private static int createProgram(String vsSrc, String fsSrc) {
        int vs = glCreateShader(GL_VERTEX_SHADER);
        glShaderSource(vs, vsSrc);
        glCompileShader(vs);
        checkShader(vs, "vertex");

        int fs = glCreateShader(GL_FRAGMENT_SHADER);
        glShaderSource(fs, fsSrc);
        glCompileShader(fs);
        checkShader(fs, "fragment");

        int program = glCreateProgram();
        glAttachShader(program, vs);
        glAttachShader(program, fs);
        glLinkProgram(program);

        if (glGetProgrami(program, GL_LINK_STATUS) == GL_FALSE) {
            String log = glGetProgramInfoLog(program);
            throw new IllegalStateException("Program link failed: " + log);
        }

        glDeleteShader(vs);
        glDeleteShader(fs);
        return program;
    }

    private static void checkShader(int shader, String label) {
        if (glGetShaderi(shader, GL_COMPILE_STATUS) == GL_FALSE) {
            String log = glGetShaderInfoLog(shader);
            throw new IllegalStateException("Shader compile failed (" + label + "): " + log);
        }
    }

    private static final String VS_SRC = """
            #version 330 core
            layout (location = 0) in vec2 aPos;
            layout (location = 1) in vec2 aOffset;

            uniform vec2 uResolution;
            uniform float uSquareSize;
            uniform vec2 uOffset;

            void main() {
                vec2 world = (aOffset + uOffset) + aPos * uSquareSize;
                vec2 ndc = vec2((world.x / uResolution.x) * 2.0 - 1.0,
                                (world.y / uResolution.y) * 2.0 - 1.0);
                gl_Position = vec4(ndc, 0.0, 1.0);
            }
            """;

    private static final String FS_SRC = """
            #version 330 core
            out vec4 FragColor;

            void main() {
                FragColor = vec4(0.1, 0.95, 0.2, 1.0);
            }
            """;
}
