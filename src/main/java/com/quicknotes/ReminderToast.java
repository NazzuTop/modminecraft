package com.quicknotes;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ReminderToast implements Toast {
    private static final long DISPLAY_TIME_MS = 6500L;
    private static final ItemStack ICON = new ItemStack(Items.CLOCK);

    private final Component title;
    private final String text;
    private Toast.Visibility wantedVisibility = Toast.Visibility.SHOW;

    public ReminderToast(Component title, String text) {
        this.title = title;
        this.text = text == null ? "" : text;
    }

    @Override
    public Toast.Visibility getWantedVisibility() {
        return this.wantedVisibility;
    }

    @Override
    public void update(ToastManager manager, long fullyVisibleForMs) {
        this.wantedVisibility = fullyVisibleForMs >= DISPLAY_TIME_MS
                ? Toast.Visibility.HIDE
                : Toast.Visibility.SHOW;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, Font font, long fullyVisibleForMs) {
        int w = this.width();
        int h = this.height();

        // Advancement-style dark frame with golden border
        graphics.fill(0, 0, w, h, 0xFF1F1F1F);
        graphics.fill(0, 0, w, 1, 0xFFFFAA00);
        graphics.fill(0, h - 1, w, h, 0xFFFFAA00);
        graphics.fill(0, 0, 1, h, 0xFFFFAA00);
        graphics.fill(w - 1, 0, w, h, 0xFFFFAA00);
        graphics.fill(2, 2, w - 2, h - 2, 0xFF141414);

        graphics.fakeItem(ICON, 8, 8);
        graphics.text(font, this.title, 30, 7, 0xFFFFD700);

        String trimmed = font.plainSubstrByWidth(this.text, w - 36);
        if (!trimmed.equals(this.text) && trimmed.length() > 3) {
            trimmed = trimmed.substring(0, trimmed.length() - 3) + "...";
        }
        graphics.text(font, Component.literal(trimmed), 30, 18, 0xFFFFFFFF);
    }
}
