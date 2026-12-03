package com.quicknotes;

import java.util.UUID;

public class NoteEntry {
    public String id;
    public String text;
    public long remindAtMs;
    public boolean reminded;

    public NoteEntry() {
        this.id = UUID.randomUUID().toString();
        this.text = "";
        this.remindAtMs = 0L;
        this.reminded = false;
    }

    public NoteEntry(String text, long delaySeconds) {
        this.id = UUID.randomUUID().toString();
        this.text = text;
        if (delaySeconds > 0) {
            this.remindAtMs = System.currentTimeMillis() + delaySeconds * 1000L;
            this.reminded = false;
        } else {
            this.remindAtMs = 0L;
            this.reminded = false;
        }
    }

    public boolean hasActiveTimer() {
        return !reminded && remindAtMs > 0L;
    }

    public long getRemainingSeconds() {
        if (!hasActiveTimer()) {
            return 0L;
        }
        long diff = remindAtMs - System.currentTimeMillis();
        return Math.max(0L, (diff + 999L) / 1000L);
    }
}
