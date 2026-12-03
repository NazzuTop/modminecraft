package com.quicknotes;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class NoteEditScreen extends Screen {
    private final Screen parent;
    private final NoteEntry editingEntry;

    private EditBox noteBox;
    private EditBox customTimeBox;
    private boolean unitMinutes = true;
    private long selectedDelaySeconds = 0L;

    public NoteEditScreen(Screen parent, NoteEntry editingEntry) {
        super(Component.translatable(editingEntry == null
                ? "quicknotes.screen.edit.title.new"
                : "quicknotes.screen.edit.title.edit"));
        this.parent = parent;
        this.editingEntry = editingEntry;
        if (editingEntry != null && editingEntry.hasActiveTimer()) {
            this.selectedDelaySeconds = editingEntry.getRemainingSeconds();
        }
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int boxWidth = Math.min(280, this.width - 40);
        int leftX = centerX - boxWidth / 2;

        this.noteBox = new EditBox(
                this.font,
                leftX,
                52,
                boxWidth,
                20,
                Component.translatable("quicknotes.screen.edit.note_label")
        );
        this.noteBox.setMaxLength(120);
        if (this.editingEntry != null && this.editingEntry.text != null) {
            this.noteBox.setValue(this.editingEntry.text);
        }
        this.addRenderableWidget(this.noteBox);
        this.setInitialFocus(this.noteBox);

        int presetY1 = 96;
        int presetY2 = 120;
        int btnW = (boxWidth - 12) / 4;

        addPresetButton(leftX, presetY1, btnW, "quicknotes.screen.edit.preset.none", 0L);
        addPresetButton(leftX + (btnW + 4), presetY1, btnW, "quicknotes.screen.edit.preset.30s", 30L);
        addPresetButton(leftX + (btnW + 4) * 2, presetY1, btnW, "quicknotes.screen.edit.preset.1m", 60L);
        addPresetButton(leftX + (btnW + 4) * 3, presetY1, btnW, "quicknotes.screen.edit.preset.5m", 300L);

        int btnW3 = (boxWidth - 8) / 3;
        addPresetButton(leftX, presetY2, btnW3, "quicknotes.screen.edit.preset.15m", 900L);
        addPresetButton(leftX + (btnW3 + 4), presetY2, btnW3, "quicknotes.screen.edit.preset.30m", 1800L);
        addPresetButton(leftX + (btnW3 + 4) * 2, presetY2, btnW3, "quicknotes.screen.edit.preset.1h", 3600L);

        int customY = 160;
        this.customTimeBox = new EditBox(
                this.font,
                leftX,
                customY,
                boxWidth - 64,
                20,
                Component.translatable("quicknotes.screen.edit.custom_label")
        );
        this.customTimeBox.setMaxLength(6);
        this.customTimeBox.setFilter(s -> s.isEmpty() || s.chars().allMatch(Character::isDigit));
        if (this.selectedDelaySeconds > 0) {
            if (this.selectedDelaySeconds % 60 == 0) {
                this.unitMinutes = true;
                this.customTimeBox.setValue(String.valueOf(this.selectedDelaySeconds / 60));
            } else {
                this.unitMinutes = false;
                this.customTimeBox.setValue(String.valueOf(this.selectedDelaySeconds));
            }
        }
        this.addRenderableWidget(this.customTimeBox);

        this.addRenderableWidget(
                Button.builder(getUnitLabel(), btn -> {
                    this.unitMinutes = !this.unitMinutes;
                    btn.setMessage(getUnitLabel());
                }).bounds(leftX + boxWidth - 60, customY, 60, 20).build()
        );

        int bottomY = this.height - 32;
        int actionW = 120;
        this.addRenderableWidget(
                Button.builder(Component.translatable("quicknotes.screen.edit.save"), btn -> saveAndClose())
                        .bounds(centerX - actionW - 4, bottomY, actionW, 20).build()
        );
        this.addRenderableWidget(
                Button.builder(Component.translatable("quicknotes.screen.edit.cancel"), btn ->
                        this.minecraft.gui.setScreen(this.parent)
                ).bounds(centerX + 4, bottomY, actionW, 20).build()
        );
    }

    private void addPresetButton(int x, int y, int width, String key, long seconds) {
        this.addRenderableWidget(
                Button.builder(Component.translatable(key), btn -> {
                    this.selectedDelaySeconds = seconds;
                    if (seconds == 0L) {
                        this.customTimeBox.setValue("");
                    } else if (seconds % 60 == 0) {
                        this.unitMinutes = true;
                        this.customTimeBox.setValue(String.valueOf(seconds / 60));
                    } else {
                        this.unitMinutes = false;
                        this.customTimeBox.setValue(String.valueOf(seconds));
                    }

                }).bounds(x, y, width, 20).build()
        );
    }

    private Component getUnitLabel() {
        return Component.translatable(this.unitMinutes
                ? "quicknotes.screen.edit.unit.min"
                : "quicknotes.screen.edit.unit.sec");
    }

    private void saveAndClose() {
        String text = this.noteBox.getValue().trim();
        if (text.isEmpty()) {
            return;
        }

        long delaySeconds = 0L;
        String rawCustom = this.customTimeBox.getValue().trim();
        if (!rawCustom.isEmpty()) {
            try {
                long val = Long.parseLong(rawCustom);
                if (val > 0) {
                    delaySeconds = this.unitMinutes ? val * 60L : val;
                }
            } catch (NumberFormatException ignored) {
                delaySeconds = this.selectedDelaySeconds;
            }
        }

        if (this.editingEntry == null) {
            NotesManager.addNote(new NoteEntry(text, delaySeconds));
        } else {
            NotesManager.updateNote(this.editingEntry, text, delaySeconds);
        }
        this.minecraft.gui.setScreen(this.parent);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        int centerX = this.width / 2;
        int boxWidth = Math.min(280, this.width - 40);
        int leftX = centerX - boxWidth / 2;

        graphics.centeredText(this.font, this.title, centerX, 16, 0xFFFFFF);
        graphics.text(this.font, Component.translatable("quicknotes.screen.edit.note_label"), leftX, 40, 0xCCCCCC);
        graphics.text(this.font, Component.translatable("quicknotes.screen.edit.timer_label"), leftX, 84, 0xCCCCCC);
        graphics.text(this.font, Component.translatable("quicknotes.screen.edit.custom_label"), leftX, 148, 0xCCCCCC);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }
}
