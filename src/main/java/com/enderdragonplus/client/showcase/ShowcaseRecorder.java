package com.enderdragonplus.client.showcase;

import com.enderdragonplus.EnderDragonPlus;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFWNativeWin32;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.TimeUnit;

public final class ShowcaseRecorder {
    public static final String AUTO_RECORD_PROPERTY = "edp.autoRecord";
    private static final String DIRECTORY = "edp_recordings";
    private static Process process;

    private ShowcaseRecorder() {
    }

    public static void start() {
        if (process != null || !Boolean.getBoolean(AUTO_RECORD_PROPERTY)) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        try {
            Path directory = minecraft.gameDirectory.toPath().resolve(DIRECTORY);
            Files.createDirectories(directory);
            String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            Path video = directory.resolve("showcase_" + stamp + ".mp4");
            Path log = directory.resolve("showcase_" + stamp + ".log");
            long handle = GLFWNativeWin32.glfwGetWin32Window(minecraft.getWindow().getWindow());
            List<String> command = List.of(
                    "ffmpeg", "-y",
                    "-f", "gdigrab",
                    "-framerate", "60",
                    "-draw_mouse", "0",
                    "-i", "hwnd=" + handle,
                    "-vf", "crop=trunc(iw/2)*2:trunc(ih/2)*2",
                    "-c:v", "libx264",
                    "-preset", "veryfast",
                    "-crf", "20",
                    "-pix_fmt", "yuv420p",
                    video.toAbsolutePath().toString()
            );
            ProcessBuilder builder = new ProcessBuilder(command);
            builder.redirectErrorStream(true);
            builder.redirectOutput(log.toFile());
            process = builder.start();
            EnderDragonPlus.LOGGER.info("Showcase recording started: {}", video.toAbsolutePath());
        } catch (IOException | RuntimeException e) {
            EnderDragonPlus.LOGGER.error("Failed to start showcase recording", e);
            process = null;
        }
    }

    public static void stop() {
        Process current = process;
        if (current == null) {
            return;
        }
        process = null;
        if (!current.isAlive()) {
            EnderDragonPlus.LOGGER.warn("Showcase recording process already exited with code {}", current.exitValue());
            return;
        }
        try {
            current.getOutputStream().write("q".getBytes(StandardCharsets.US_ASCII));
            current.getOutputStream().flush();
            if (!current.waitFor(30, TimeUnit.SECONDS)) {
                current.destroy();
            }
            EnderDragonPlus.LOGGER.info("Showcase recording stopped");
        } catch (IOException | InterruptedException e) {
            EnderDragonPlus.LOGGER.error("Failed to stop showcase recording cleanly", e);
            current.destroy();
        }
    }
}
