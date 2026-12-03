package com.quicknotes;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

import java.util.List;

public final class SoundCatalog {
    public record SoundOption(String id, String name) {}

    public static final List<SoundOption> SOUNDS = List.of(
            new SoundOption("entity.experience_orb.pickup", "Сфера опыта"),
            new SoundOption("entity.player.levelup", "Новый уровень"),
            new SoundOption("ui.toast.challenge_complete", "Ачивка (Испытание)"),
            new SoundOption("ui.toast.in", "Всплывашка Toast"),
            new SoundOption("block.bell.use", "Колокол (удар)"),
            new SoundOption("block.bell.resonate", "Колокол (звон)"),
            new SoundOption("block.note_block.bell", "Нотный: Колокольчик"),
            new SoundOption("block.note_block.chime", "Нотный: Перезвон"),
            new SoundOption("block.note_block.pling", "Нотный: Плинг"),
            new SoundOption("block.note_block.harp", "Нотный: Арфа"),
            new SoundOption("block.note_block.flute", "Нотный: Флейта"),
            new SoundOption("block.note_block.xylophone", "Нотный: Ксилофон"),
            new SoundOption("block.note_block.iron_xylophone", "Нотный: Вибрафон"),
            new SoundOption("block.note_block.bit", "Нотный: 8-бит"),
            new SoundOption("block.amethyst_block.chime", "Звон аметиста"),
            new SoundOption("block.amethyst_cluster.break", "Кристалл аметиста"),
            new SoundOption("block.anvil.land", "Наковальня"),
            new SoundOption("block.beacon.activate", "Активация маяка"),
            new SoundOption("block.beacon.power_select", "Эффект маяка"),
            new SoundOption("item.totem.use", "Тотем бессмертия"),
            new SoundOption("block.enchantment_table.use", "Стол зачарования"),
            new SoundOption("block.end_portal.spawn", "Портал в Энд"),
            new SoundOption("block.portal.trigger", "Портал в Незер"),
            new SoundOption("entity.ender_dragon.growl", "Рёв дракона"),
            new SoundOption("entity.wither.spawn", "Призыв Иссушителя"),
            new SoundOption("entity.warden.sonic_boom", "Удар Вардена"),
            new SoundOption("entity.warden.heartbeat", "Сердце Вардена"),
            new SoundOption("entity.lightning_bolt.thunder", "Раскат грома"),
            new SoundOption("entity.firework_rocket.twinkle", "Фейерверк"),
            new SoundOption("entity.cat.ambient", "Мяуканье кошки"),
            new SoundOption("entity.villager.yes", "Житель (Да)"),
            new SoundOption("entity.allay.ambient_with_item", "Тихоня (Эллей)"),
            new SoundOption("item.goat_horn.sound.0", "Козий рог"),
            new SoundOption("ui.button.click", "Клик кнопки")
    );

    private SoundCatalog() {}

    public static SoundEvent resolve(String id) {
        if (id != null && !id.isEmpty()) {
            try {
                Identifier identifier = Identifier.withDefaultNamespace(id);
                SoundEvent found = BuiltInRegistries.SOUND_EVENT.getValue(identifier);
                if (found != null) {
                    return found;
                }
            } catch (Exception ignored) {
            }
        }
        return SoundEvents.EXPERIENCE_ORB_PICKUP;
    }
}
