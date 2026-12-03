package com.quicknotes;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class NotesListScreen extends Screen {
    private static final int ROW_HEIGHT = 24;
    private static final int ROWS_PER_PAGE = 7;

    private final Screen parent;
    private int scrollOffset = 0;

    public NotesListScreen(Screen parent) {
        super(Component.translatable("quicknotes.screen.list.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        rebuildWidgetsList();
    }

    private void rebuildWidgetsList() {
        this.clearWidgets();

        List<NoteEntry> notes = NotesManager.getNotes();
        int maxOffset = Math.max(0, notes.size() - ROWS_PER_PAGE);
        if (scrollOffset > maxOffset) {
            scrollOffset = maxOffset;
        }
        if (scrollOffset < 0) {
            scrollOffset = 0;
        }

        int listWidth = Math.min(340, this.width - 40);
        int startX = (this.width - listWidth) / 2;
        int startY = 40;

        int end = Math.min(notes.size(), scrollOffset + ROWS_PER_PAGE);
        for (int i = scrollOffset; i < end; i++) {
            final NoteEntry note = notes.get(i);
            int rowY = startY + (i - scrollOffset) * ROW_HEIGHT;

            int deleteWidth = 20;
            int editWidth = 42;
            int gap = 4;
            int mainWidth = listWidth - deleteWidth - editWidth - gap * 2;

            String label = formatRowLabel(note);
            this.addRenderableWidget(
                    Button.builder(Component.literal(label), btn ->
                            this.minecraft.gui.setScreen(new NoteEditScreen(this, note))
                    ).bounds(startX, rowY, mainWidth, 20).build()
            );

            this.addRenderableWidget(
                    Button.builder(Component.translatable("quicknotes.screen.list.edit"), btn ->
                            this.minecraft.gui.setScreen(new NoteEditScreen(this, note))
                    ).bounds(startX + mainWidth + gap, rowY, editWidth, 20).build()
            );

            this.addRenderableWidget(
                    Button.builder(Component.translatable("quicknotes.screen.list.delete"), btn -> {
                        NotesManager.deleteNote(note);
                        rebuildWidgetsList();
                    }).bounds(startX + mainWidth + gap + editWidth + gap, rowY, deleteWidth, 20).build()
            );
        }

        int bottomY = this.height - 32;
        int btnWidth = 140;
        this.addRenderableWidget(
                Button.builder(Component.translatable("quicknotes.screen.list.add"), btn ->
                        this.minecraft.gui.setScreen(new NoteEditScreen(this, null))
                ).bounds(this.width / 2 - btnWidth - 4, bottomY, btnWidth, 20).build()
        );

        this.addRenderableWidget(
                Button.builder(Component.translatable("quicknotes.screen.list.done"), btn ->
                        this.minecraft.gui.setScreen(this.parent)
                ).bounds(this.width / 2 + 4, bottomY, btnWidth, 20).build()
        );
    }

    private String formatRowLabel(NoteEntry note) {
        String text = note.text == null ? "" : note.text.trim();
        if (text.length() > 26) {
            text = text.substring(0, 23) + "...";
        }
        String timer;
        if (note.hasActiveTimer()) {
            long sec = note.getRemainingSeconds();
            long h = sec / 3600;
            long m = (sec % 3600) / 60;
            long s = sec % 60;
            if (h > 0) {
                timer = String.format("%d:%02d:%02d", h, m, s);
            } else {
                timer = String.format("%02d:%02d", m, s);
            }
        } else if (note.reminded) {
            timer = Component.translatable("quicknotes.screen.list.reminded").getString();
        } else {
            timer = Component.translatable("quicknotes.screen.list.no_timer").getString();
        }
        return text + "  [" + timer + "]";
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        List<NoteEntry> notes = NotesManager.getNotes();
        int maxOffset = Math.max(0, notes.size() - ROWS_PER_PAGE);
        if (maxOffset > 0) {
            if (scrollY < 0 && scrollOffset < maxOffset) {
                scrollOffset++;
                rebuildWidgetsList();
                return true;
            } else if (scrollY > 0 && scrollOffset > 0) {
                scrollOffset--;
                rebuildWidgetsList();
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, this.title, this.width / 2, 16, 0xFFFFFF);

        if (NotesManager.getNotes().isEmpty()) {
            graphics.centeredText(
                    this.font,
                    Component.translatable("quicknotes.screen.list.empty"),
                    this.width / 2,
                    this.height / 2 - 10,
                    0xAAAAAA
            );
        }
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }
}
