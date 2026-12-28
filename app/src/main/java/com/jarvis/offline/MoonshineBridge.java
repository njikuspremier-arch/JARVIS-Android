package com.jarvis.offline;

import android.content.Context;
import ai.moonshine.voice.Transcriber;
import ai.moonshine.voice.JNI;
import ai.moonshine.voice.Transcript;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.BufferedInputStream;

/**
 * Moonshine Tiny FR runtime adapter.
 *
 * Expected model directory contains Moonshine ORT-format encoder_model.ort,
 * decoder_model_merged.ort and tokenizer.bin. The published French ONNX
 * checkpoint still needs conversion into these runtime assets before it can
 * be activated; this adapter deliberately refuses to load raw .onnx files.
 */
public final class MoonshineBridge {
    private static Transcriber engine;
    private static String loadedRoot;
    private MoonshineBridge() {}

    public static synchronized void initialize(File modelDir) {
        if (engine != null && modelDir.getAbsolutePath().equals(loadedRoot)) return;
        release();
        File encoder = new File(modelDir, "encoder_model.ort");
        File decoder = new File(modelDir, "decoder_model_merged.ort");
        File tokenizer = new File(modelDir, "tokenizer.bin");
        if (!encoder.isFile() || !decoder.isFile() || !tokenizer.isFile()) {
            throw new IllegalStateException("Moonshine FR incomplet : fichiers ORT et tokenizer.bin requis");
        }
        Transcriber candidate = new Transcriber();
        candidate.loadFromFiles(modelDir.getAbsolutePath(), JNI.MOONSHINE_MODEL_ARCH_TINY);
        engine = candidate;
        loadedRoot = modelDir.getAbsolutePath();
    }

    public static synchronized String transcribe(File modelDir, String wavPath) throws Exception {
        initialize(modelDir);
        float[] audio = readPcm16Wav(wavPath);
        Transcript result = engine.transcribeWithoutStreaming(audio, 16000, 0);
        return result == null ? "" : result.text().trim();
    }

    public static synchronized void release() {
        if (engine != null) {
            try { engine.close(); } catch (Exception ignored) {}
            engine = null;
            loadedRoot = null;
        }
    }

    private static float[] readPcm16Wav(String path) throws IOException {
        byte[] b;
        try (BufferedInputStream in = new BufferedInputStream(new FileInputStream(path))) {
            b = new byte[(int)new File(path).length()];
            int at = 0, n;
            while (at < b.length && (n = in.read(b, at, b.length - at)) > 0) at += n;
            if (at != b.length) throw new IOException("WAV tronqué");
        }
        if (b.length < 44 || b[0] != 'R' || b[1] != 'I' || b[2] != 'F' || b[3] != 'F')
            throw new IOException("WAV invalide");
        int rate = le32(b, 24), channels = le16(b, 22), bits = le16(b, 34), data = 44;
        if (rate != 16000 || channels != 1 || bits != 16) throw new IOException("Audio attendu : mono PCM16 à 16 kHz");
        int count = Math.max(0, (b.length - data) / 2);
        float[] samples = new float[count];
        for (int i = 0; i < count; i++) {
            short v = (short)((b[data + i*2] & 255) | (b[data + i*2 + 1] << 8));
            samples[i] = v / 32768.0f;
        }
        return samples;
    }
    private static int le16(byte[] b,int p){return (b[p]&255)|((b[p+1]&255)<<8);}
    private static int le32(byte[] b,int p){return le16(b,p)|(le16(b,p+2)<<16);}
}
