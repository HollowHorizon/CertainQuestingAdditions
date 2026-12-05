package ru.hollowhorizon.additions.questing.client;

import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftbquests.quest.theme.QuestTheme;
import dev.ftb.mods.ftbquests.quest.theme.property.IntProperty;
import dev.ftb.mods.ftbquests.quest.theme.property.ThemeProperty;

public final class ChapterScrollbarTheme {
    public static final IntProperty WIDTH = new IntProperty("cqa_chapter_scrollbar_width", 3, 16) {
        @Override
        public Integer getDefaultValue() {
            return 5;
        }
    };
    public static final ThemeProperty<Color4I> TRACK = color("track", 0x252a32);
    public static final ThemeProperty<Color4I> THUMB = color("thumb", 0x939eaf);
    public static final ThemeProperty<Color4I> HOVER = color("hover", 0xc2cfe1);
    public static final ThemeProperty<Color4I> DRAG = color("drag", 0xf4f7fc);

    private ChapterScrollbarTheme() {
    }

    public static QuestTheme currentTheme() {
        //? if >= 1.21.1 {
        return QuestTheme.getInstance();
        //?} else {
        /*return QuestTheme.instance;
        *///?}
    }

    private static ThemeProperty<Color4I> color(String name, int fallback) {
        return new ThemeProperty<>("cqa_chapter_scrollbar_" + name, Color4I.rgb(fallback)) {
            @Override
            public Color4I parse(String value) {
                return value.matches("#[0-9a-fA-F]{6}") ? Color4I.rgb(Integer.parseInt(value.substring(1), 16)) : null;
            }
        };
    }
}
