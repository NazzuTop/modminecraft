package com.quicknotes;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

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
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type LIST_TYPE = new TypeToken<List<NoteEntry>>() {}.getType();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("quicknotes.json");

    private static final List<NoteEntry> NOTES = new ArrayList<>();

    private NotesManager() {}

    public static void load() {
        NOTES.clear();
        if (!Files.exists(CONFIG_PATH)) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) {
            List<NoteEntry> loaded = GSON.fromJson(reader, LIST_TYPE);
            if (loaded != null) {
                NOTES.addAll(loaded);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH, StandardCharsets.UTF_8)) {
                GSON.toJson(NOTES, LIST_TYPE, writer);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<NoteEntry> getNotes() {
        return Collections.unmodifiableList(NOTES);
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
        Component body = Component.literal(note.text);

        client.gui.toastManager().addToast(
                new SystemToast(SystemToast.SystemToastId.NARRATOR_TOGGLE, title, body)
        );

        client.getSoundManager().play(
                SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F)
        );

        if (client.player != null) {
            client.player.sendSystemMessage(
                    Component.literal("§e")
                            .append(Component.translatable("quicknotes.chat.prefix"))
                            .append(Component.literal("§f" + note.text))
            );
        }
    }
}
