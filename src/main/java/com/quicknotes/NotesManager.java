package com.quicknotes;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class NotesManager {
    public static class Settings {
        public String soundId = "entity.experience_orb.pickup";
        public float volume = 1.0F;
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type LIST_TYPE = new TypeToken<List<NoteEntry>>() {}.getType();
    private static final Path NOTES_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("quicknotes.json");
    private static final Path SETTINGS_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("quicknotes_settings.json");

    private static final List<NoteEntry> NOTES = new ArrayList<>();
    private static Settings settings = new Settings();

    private NotesManager() {}

    public static void load() {
        loadNotes();
        loadSettings();
    }

    private static void loadNotes() {
        NOTES.clear();
        if (!Files.exists(NOTES_PATH)) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(NOTES_PATH, StandardCharsets.UTF_8)) {
            List<NoteEntry> loaded = GSON.fromJson(reader, LIST_TYPE);
            if (loaded != null) {
                NOTES.addAll(loaded);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void loadSettings() {
        if (!Files.exists(SETTINGS_PATH)) {
            settings = new Settings();
            return;
        }
        try (Reader reader = Files.newBufferedReader(SETTINGS_PATH, StandardCharsets.UTF_8)) {
            Settings loaded = GSON.fromJson(reader, Settings.class);
            if (loaded != null) {
                settings = loaded;
                if (settings.volume < 0.0F) settings.volume = 0.0F;
                if (settings.volume > 1.0F) settings.volume = 1.0F;
                if (settings.soundId == null || settings.soundId.isEmpty()) {
                    settings.soundId = "entity.experience_orb.pickup";
                }
            }
        } catch (Exception e) {
            settings = new Settings();
            e.printStackTrace();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(NOTES_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(NOTES_PATH, StandardCharsets.UTF_8)) {
                GSON.toJson(NOTES, LIST_TYPE, writer);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void saveSettings() {
        try {
            Files.createDirectories(SETTINGS_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(SETTINGS_PATH, StandardCharsets.UTF_8)) {
                GSON.toJson(settings, writer);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static Settings getSettings() {
        return settings;
    }

    public static List<NoteEntry> getNotes() {
        return Collections.unmodifiableList(NOTES);
    }

    public static int getActiveTimerCount() {
        int count = 0;
        for (NoteEntry note : NOTES) {
            if (note.hasActiveTimer()) {
                count++;
            }
        }
        return count;
    }

    public static void addNote(NoteEntry entry) {
        NOTES.add(0, entry);
        save();
    }

    public static void updateNote(NoteEntry entry, String newText, long delaySeconds) {
        entry.text = newText;
        if (delaySeconds > 0) {
            entry.remindAtMs = System.currentTimeMillis() + delaySeconds * 1000L;
            entry.reminded = false;
        } else {
            entry.remindAtMs = 0L;
            entry.reminded = false;
        }
        save();
    }

    public static void deleteNote(NoteEntry entry) {
        NOTES.remove(entry);
        save();
    }

    public static void playSelectedSound(Minecraft client) {
        if (settings.volume <= 0.001F) {
            return;
        }
        SoundEvent sound = SoundCatalog.resolve(settings.soundId);
        client.getSoundManager().play(SimpleSoundInstance.forUI(sound, 1.0F, settings.volume));
    }

    public static void tick(Minecraft client) {
        if (client.level == null) {
            return;
        }
        long now = System.currentTimeMillis();
        boolean changed = false;

        for (NoteEntry note : NOTES) {
            if (!note.reminded && note.remindAtMs > 0L && now >= note.remindAtMs) {
                note.reminded = true;
                note.remindAtMs = 0L;
                changed = true;
                triggerNotification(client, note);
            }
        }

        if (changed) {
            save();
        }
    }

    private static void triggerNotification(Minecraft client, NoteEntry note) {
        Component title = Component.translatable("quicknotes.toast.title");
        client.gui.toastManager().addToast(new ReminderToast(title, note.text));

        playSelectedSound(client);

        if (client.player != null) {
            String divider = "§6§m                                        §r";
            client.player.sendSystemMessage(Component.literal(divider));
            client.player.sendSystemMessage(
                    Component.literal("§6")
                            .append(Component.translatable("quicknotes.chat.header"))
                            .append(Component.literal("§f§l" + note.text))
            );
            client.player.sendSystemMessage(Component.literal(divider));
        }
    }
}
