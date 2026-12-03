package com.quicknotes;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class NotesSettingsScreen extends Screen {
    private static final int COLS = 2;
    private static final int ROWS = 6;
    private static final int PAGE_SIZE = COLS * ROWS;

    private final Screen parent;
    private int page = 0;

    public NotesSettingsScreen(Screen parent) {
        super(Component.translatable("quicknotes.screen.settings.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        rebuild();
    }

    private void rebuild() {
        this.clearWidgets();

        int panelWidth = Math.min(360, this.width - 32);
        int leftX = (this.width - panelWidth) / 2;
        NotesManager.Settings settings = NotesManager.getSettings();

        // Volume slider
        int sliderW = panelWidth - 74;
        this.addRenderableWidget(new AbstractSliderButton(
                leftX,
                38,
                sliderW,
                20,
                volumeLabel(settings.volume),
                settings.volume
        ) {
            @Override
            protected void updateMessage() {
                this.setMessage(volumeLabel((float) this.value));
            }

            @Override
            protected void applyValue() {
                settings.volume = (float) this.value;
                NotesManager.saveSettings();
            }
        });

        // Test sound button
        this.addRenderableWidget(
                Button.builder(Component.translatable("quicknotes.screen.settings.test"), btn ->
                        NotesManager.playSelectedSound(this.minecraft)
                ).bounds(leftX + sliderW + 6, 38, 68, 20).build()
        );

        // Sound grid (2 columns x 6 rows)
        List<SoundCatalog.SoundOption> sounds = SoundCatalog.SOUNDS;
        int totalPages = Math.max(1, (sounds.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        if (page >= totalPages) page = totalPages - 1;
        if (page < 0) page = 0;

        int startIdx = page * PAGE_SIZE;
        int endIdx = Math.min(sounds.size(), startIdx + PAGE_SIZE);

        int gapX = 6;
        int colW = (panelWidth - gapX) / 2;
        int startY = 82;
        int rowH = 23;

        for (int i = startIdx; i < endIdx; i++) {
            SoundCatalog.SoundOption opt = sounds.get(i);
            int local = i - startIdx;
            int col = local % COLS;
            int row = local / COLS;

            int bx = leftX + col * (colW + gapX);
            int by = startY + row * rowH;

            boolean selected = opt.id().equals(settings.soundId);
            String label = (selected ? "§a▶ " : "") + opt.name();

            this.addRenderableWidget(
                    Button.builder(Component.literal(label), btn -> {
                        settings.soundId = opt.id();
                        NotesManager.saveSettings();
                        NotesManager.playSelectedSound(this.minecraft);
                        rebuild();
                    }).bounds(bx, by, colW, 20).build()
            );
        }

        // Bottom bar: Prev / Done / Next
        int bottomY = this.height - 32;
        int navW = 84;
        int doneW = 120;

        Button prevBtn = Button.builder(Component.translatable("quicknotes.screen.settings.prev"), btn -> {
            if (page > 0) {
                page--;
                rebuild();
            }
        }).bounds(this.width / 2 - doneW / 2 - navW - 6, bottomY, navW, 20).build();
        prevBtn.active = page > 0;
        this.addRenderableWidget(prevBtn);

        this.addRenderableWidget(
                Button.builder(Component.translatable("quicknotes.screen.settings.done"), btn ->
                        this.minecraft.gui.setScreen(this.parent)
                ).bounds(this.width / 2 - doneW / 2, bottomY, doneW, 20).build()
        );

        Button nextBtn = Button.builder(Component.translatable("quicknotes.screen.settings.next"), btn -> {
            if (page < totalPages - 1) {
                page++;
                rebuild();
            }
        }).bounds(this.width / 2 + doneW / 2 + 6, bottomY, navW, 20).build();
        nextBtn.active = page < totalPages - 1;
        this.addRenderableWidget(nextBtn);
    }

    private Component volumeLabel(float vol) {
        int pct = Math.round(vol * 100.0F);
        return Component.translatable("quicknotes.screen.settings.volume", pct);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int totalPages = Math.max(1, (SoundCatalog.SOUNDS.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        if (scrollY < 0 && page < totalPages - 1) {
            page++;
            rebuild();
            return true;
        } else if (scrollY > 0 && page > 0) {
            page--;
            rebuild();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        int panelWidth = Math.min(360, this.width - 32);
        int leftX = (this.width - panelWidth) / 2;

        graphics.centeredText(this.font, this.title, this.width / 2, 14, 0xFFFFFF);
        graphics.text(this.font, Component.translatable("quicknotes.screen.settings.sound_label"), leftX, 68, 0xCCCCCC);

        int totalPages = Math.max(1, (SoundCatalog.SOUNDS.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        String pageInfo = (page + 1) + " / " + totalPages;
        graphics.centeredText(this.font, Component.literal(pageInfo), this.width / 2, this.height - 46, 0x999999);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }
}
