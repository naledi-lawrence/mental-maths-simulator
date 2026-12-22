import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

public class SoundManager {
    private static boolean enabled = true;
    private static final float SAMPLE_RATE = 44100f;

    public static void setEnabled(boolean value) {
        enabled = value;
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void playCountdownTick() {
        playSequence(new double[][] { { 440, 100 } });
    }

    public static void playGo() {
        playSequence(new double[][] { { 880, 200 } });
    }

    public static void playCorrect() {
        playSequence(new double[][] { { 523.25, 80 }, { 659.25, 130 } });
    }

    public static void playWrong() {
        playSequence(new double[][] { { 220, 180 } });
    }

    public static void playFanfare() {
        playSequence(new double[][] { { 523.25, 90 }, { 659.25, 90 }, { 783.99, 180 } });
    }

    // Plays tones on a background thread so Swing's UI never freezes
    private static void playSequence(double[][] notes) {
        if (!enabled) return;

        Thread soundThread = new Thread(() -> {
            AudioFormat format = new AudioFormat(SAMPLE_RATE, 8, 1, true, true);
            try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                line.open(format);
                line.start();
                for (double[] note : notes) {
                    writeTone(line, note[0], (int) note[1]);
                }
                line.drain();
            } catch (Exception ignored) {
                // Fail silently if a device has no audio output
            }
        });
        soundThread.setDaemon(true);
        soundThread.start();
    }

    private static void writeTone(SourceDataLine line, double freqHz, int durationMs) {
        int totalSamples = (int) (SAMPLE_RATE * durationMs / 1000.0);
        byte[] buffer = new byte[totalSamples];

        for (int i = 0; i < totalSamples; i++) {
            double angle = 2.0 * Math.PI * i * freqHz / SAMPLE_RATE;
            // Fade out the last 15% to prevent speaker clicking
            double envelope = 1.0;
            int fadeStart = (int) (totalSamples * 0.85);
            if (i > fadeStart) {
                envelope = (double) (totalSamples - i) / (totalSamples - fadeStart);
            }
            buffer[i] = (byte) (Math.sin(angle) * 60.0 * envelope);
        }

        line.write(buffer, 0, buffer.length);
    }
}