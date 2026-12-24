package dev.cluster;

import java.nio.ShortBuffer;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.ALC10;
import org.lwjgl.system.MemoryUtil;

/** Toggle sounds, played through the game's own OpenAL device (javax.sound stayed silent in game). */
final class Sounds {
    static final int RATE = 44100;
    private static final double[][] NOTES = { { 262.0, 392.0 }, { 523.0, 784.0 }, { 1047.0, 1568.0 } };
    private static final int[] buffers = new int[6];
    private static int source;
    private static boolean failed;

    static short[] synth(final int variant, final boolean on) {
        final int note = RATE * 75 / 1000;
        final int tail = RATE * 140 / 1000;
        final short[] out = new short[note + tail];
        for (int k = 0; k < 2; ++k) {
            final double hz = NOTES[variant][on ? k : 1 - k];
            final int start = k * note;
            for (int i = 0; i < tail && start + i < out.length; ++i) {
                final double t = i / (double) RATE;
                final double envelope = Math.min(1.0, i / 150.0) * Math.exp(-t * 28.0) * Math.min(1.0, (tail - i) / 400.0);
                final double phase = 2.0 * Math.PI * hz * t;
                final double wave = Math.sin(phase) + 0.35 * Math.sin(2.0 * phase) + 0.12 * Math.sin(3.0 * phase);
                final double mixed = out[start + i] + wave * envelope * 19000.0;
                out[start + i] = (short) Math.max(-32767.0, Math.min(32767.0, mixed));
            }
        }
        return out;
    }

    static void toggle(final boolean on) {
        try {
            if (ALC10.alcGetCurrentContext() == 0L) {
                return; // no audio device: any AL call would abort the game
            }
            final int variant = Math.max(0, Math.min(2, (int) Module.THEME.get("Sound")));
            AL10.alGetError();
            if (source == 0 || !AL10.alIsSource(source)) {
                source = AL10.alGenSources();
            }
            AL10.alSourceStop(source);
            AL10.alSourcei(source, 0x1009, 0);
            final int slot = variant * 2 + (on ? 1 : 0);
            if (buffers[slot] == 0 || !AL10.alIsBuffer(buffers[slot])) {
                final short[] samples = synth(variant, on);
                final ShortBuffer data = MemoryUtil.memAllocShort(samples.length);
                try {
                    data.put(samples).flip();
                    buffers[slot] = AL10.alGenBuffers();
                    AL10.alBufferData(buffers[slot], 0x1101, data, RATE);
                } finally {
                    MemoryUtil.memFree(data);
                }
            }
            AL10.alSourcei(source, 0x1009, buffers[slot]);
            AL10.alSourcei(source, 0x202, 1);
            AL10.alSource3f(source, 0x1004, 0.0f, 0.0f, 0.0f);
            AL10.alSourcef(source, 0x1021, 0.0f);
            AL10.alSourcef(source, 0x100A, Module.THEME.get("Volume"));
            AL10.alSourcePlay(source);
            final int error = AL10.alGetError();
            if (error != 0 && !failed) {
                failed = true;
                System.err.println("[Cluster] sound: OpenAL error " + error);
            }
        } catch (final Throwable t) {
            if (!failed) {
                failed = true;
                System.err.println("[Cluster] sound: " + t);
            }
        }
    }
}
