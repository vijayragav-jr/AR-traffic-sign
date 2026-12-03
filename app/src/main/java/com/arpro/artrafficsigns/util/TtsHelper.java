package com.arpro.artrafficsigns.util;

import android.content.Context;
import android.speech.tts.TextToSpeech;

import java.util.Locale;

public class TtsHelper implements TextToSpeech.OnInitListener {

    private TextToSpeech tts;
    private boolean ready = false;
    private String pendingText = null;

    public TtsHelper(Context context) {
        try {
            tts = new TextToSpeech(context.getApplicationContext(), this);
        } catch (Throwable ignored) {}
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS && tts != null) {
            int res = tts.setLanguage(new Locale("en", "IN"));
            if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts.setLanguage(Locale.US);
            }
            tts.setSpeechRate(0.95f);
            ready = true;
            if (pendingText != null) {
                String text = pendingText;
                pendingText = null;
                speak(text);
            }
        }
    }

    public void speak(String text) {
        if (text == null || text.isEmpty() || tts == null) return;
        if (!ready) {
            pendingText = text;
            return;
        }
        try {
            tts.stop();
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "rto_tts_" + System.currentTimeMillis());
        } catch (Throwable ignored) {}
    }

    public void shutdown() {
        pendingText = null;
        if (tts != null) {
            try {
                tts.stop();
                tts.shutdown();
            } catch (Throwable ignored) {}
        }
    }
}
