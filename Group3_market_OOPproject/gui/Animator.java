package market.gui;

import javax.swing.*;
import java.awt.*;
import java.util.function.DoubleConsumer;

/**
 * Smooth 60 FPS Swing animation helpers (cubic easing, color lerping, number counting).
 */
public final class Animator {
    private static final int FRAME_MS = 16;

    private Animator() {
    }

    public static double easeOutCubic(double t) {
        double inv = 1.0 - clamp01(t);
        return 1.0 - inv * inv * inv;
    }

    public static double easeInOutQuad(double t) {
        t = clamp01(t);
        return t < 0.5 ? 2.0 * t * t : 1.0 - Math.pow(-2.0 * t + 2.0, 2) / 2.0;
    }

    public static double clamp01(double v) {
        if (v < 0.0) return 0.0;
        return Math.min(1.0, v);
    }

    public static Color lerpColor(Color from, Color to, double t) {
        double k = clamp01(t);
        int r = (int) Math.round(from.getRed() + (to.getRed() - from.getRed()) * k);
        int g = (int) Math.round(from.getGreen() + (to.getGreen() - from.getGreen()) * k);
        int b = (int) Math.round(from.getBlue() + (to.getBlue() - from.getBlue()) * k);
        int a = (int) Math.round(from.getAlpha() + (to.getAlpha() - from.getAlpha()) * k);
        return new Color(r, g, b, a);
    }

    public static Timer run(int durationMs, DoubleConsumer onProgress, Runnable onComplete) {
        final long startNs = System.nanoTime();
        final double durNs = Math.max(1, durationMs) * 1_000_000.0;
        final Timer[] ref = new Timer[1];
        ref[0] = new Timer(FRAME_MS, e -> {
            double raw = (System.nanoTime() - startNs) / durNs;
            if (raw >= 1.0) {
                ref[0].stop();
                onProgress.accept(1.0);
                if (onComplete != null) onComplete.run();
            } else {
                onProgress.accept(raw);
            }
        });
        ref[0].setInitialDelay(0);
        ref[0].start();
        return ref[0];
    }

    public static Timer run(int durationMs, DoubleConsumer onProgress) {
        return run(durationMs, onProgress, null);
    }

    public static void stopQuietly(Timer timer) {
        if (timer != null && timer.isRunning()) {
            timer.stop();
        }
    }
}
