package com.quicknotes;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;

public class QuickNotesClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        NotesManager.load();

        ClientTickEvents.END_CLIENT_TICK.register(NotesManager::tick);

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof PauseScreen) {
                Button notesButton = Button.builder(
                                Component.translatable("quicknotes.button.pause"),
                                btn -> client.gui.setScreen(new NotesListScreen(screen))
                        )
                        .bounds(scaledWidth / 2 + 108, scaledHeight / 4 + 48, 62, 20)
                        .tooltip(Tooltip.create(Component.translatable("quicknotes.button.pause.tooltip")))
                        .build();

                Screens.getWidgets(screen).add(notesButton);
            }
        });
    }
}
