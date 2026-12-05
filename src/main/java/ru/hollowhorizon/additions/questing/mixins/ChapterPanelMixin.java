package ru.hollowhorizon.additions.questing.mixins;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
//? if >= 1.21.11 {
import dev.ftb.mods.ftblibrary.client.gui.input.MouseButton;
import dev.ftb.mods.ftblibrary.client.gui.theme.Theme;
import dev.ftb.mods.ftblibrary.client.gui.widget.Panel;
//?} else {
/*import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftblibrary.ui.input.MouseButton;
*///?}
import dev.ftb.mods.ftbquests.client.gui.quests.ChapterPanel;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.hollowhorizon.additions.questing.client.ChapterScrollbarTheme;
import ru.hollowhorizon.additions.questing.client.FtbIconRenderer;
import ru.hollowhorizon.additions.questing.config.QuestAnimationsConfig;

@Mixin(value = ChapterPanel.class, remap = false)
public abstract class ChapterPanelMixin extends Panel {
    public ChapterPanelMixin(Panel panel) {
        super(panel);
    }

    @Unique
    private static final int CQA_SCROLLBAR_INSET = 1;
    @Unique
    private int cqa$thumbGrab = -1;
    @Unique
    private int cqa$scrollbarWidth;

    @Inject(method = "alignWidgets", at = @At(value = "INVOKE",
            target = "Ldev/ftb/mods/ftbquests/client/gui/quests/ChapterPanel;getContentHeight()I"))
    private void cqa$layoutScrollbar(CallbackInfo ci) {
        int range = Math.max(0, getContentHeight() - height);
        setScrollY(MathHelper.clamp(getScrollY(), 0, range));
        cqa$scrollbarWidth = QuestAnimationsConfig.CHAPTER_SCROLLBAR.get() && range > 0 && cqa$trackHeight(height) > 1
                ? ChapterScrollbarTheme.currentTheme().get(ChapterScrollbarTheme.WIDTH) : 0;
        if (cqa$scrollbarWidth > 0) {
            // The rows have already been sized. Put the track alongside them.
            setWidth(width + cqa$scrollbarWidth);
        } else {
            cqa$thumbGrab = -1;
        }
    }

    @WrapWithCondition(method = "updateMouseOver", at = @At(value = "INVOKE",
            target = "Ldev/ftb/mods/ftbquests/client/gui/quests/ChapterPanel;setExpanded(Z)V"))
    private boolean cqa$allowCollapse(ChapterPanel panel, boolean expanded) {
        if (cqa$scrollbarWidth == 0) {
            return true;
        }
        if (cqa$thumbGrab >= 0 && isMouseButtonDown(MouseButton.LEFT)) {
            return false;
        }

        int right = getX() + width;
        return right <= 0 || getMouseX() < right || getMouseX() >= right + 6
                || getMouseY() < getY() || getMouseY() >= getY() + height;
    }

    @Inject(method = "setExpanded", at = @At("HEAD"))
    private void cqa$endDragOnCollapse(boolean expanded, CallbackInfo ci) {
        if (!expanded) {
            cqa$thumbGrab = -1;
        }
    }

    @Inject(method = "drawBackground", at = @At("TAIL"))
    private void cqa$drawScrollbar(DrawContext graphics, Theme theme, int x, int y, int w, int h, CallbackInfo ci) {
        int range = getContentHeight() - h;
        int trackHeight = cqa$trackHeight(h);
        if (cqa$scrollbarWidth == 0 || range <= 0 || trackHeight <= 1) {
            return;
        }

        int trackY = y + CQA_SCROLLBAR_INSET;
        int thumbHeight = cqa$thumbHeight(trackHeight, h);
        int travel = trackHeight - thumbHeight;
        if (cqa$thumbGrab >= 0) {
            if (isMouseButtonDown(MouseButton.LEFT)) {
                int thumbY = getMouseY() - trackY - cqa$thumbGrab;
                setScrollY(range * MathHelper.clamp(thumbY / (double) travel, 0, 1));
            } else {
                cqa$thumbGrab = -1;
            }
        }

        int trackX = x + w - cqa$scrollbarWidth;
        int thumbY = trackY + cqa$thumbOffset(range, travel);
        var questTheme = ChapterScrollbarTheme.currentTheme();
        boolean overThumb = cqa$isOverTrack() && getMouseY() >= thumbY && getMouseY() < thumbY + thumbHeight;
        var thumb = cqa$thumbGrab >= 0 ? ChapterScrollbarTheme.DRAG
                : overThumb ? ChapterScrollbarTheme.HOVER : ChapterScrollbarTheme.THUMB;
        FtbIconRenderer.draw(questTheme.get(ChapterScrollbarTheme.TRACK), graphics, trackX, trackY, cqa$scrollbarWidth, trackHeight);
        FtbIconRenderer.draw(questTheme.get(thumb), graphics, trackX + CQA_SCROLLBAR_INSET, thumbY,
                cqa$scrollbarWidth - 2 * CQA_SCROLLBAR_INSET, thumbHeight);
    }

    @Override
    public boolean mousePressed(MouseButton button) {
        cqa$thumbGrab = -1;
        return cqa$grabScrollbar(button) || super.mousePressed(button);
    }

    @Override
    public boolean mouseDoubleClicked(MouseButton button) {
        return cqa$grabScrollbar(button) || super.mouseDoubleClicked(button);
    }

    @Override
    public void mouseReleased(MouseButton button) {
        if (button == MouseButton.LEFT) {
            cqa$thumbGrab = -1;
        }
        super.mouseReleased(button);
    }

    @Override
    public boolean mouseDragged(int button, double dragX, double dragY) {
        return (cqa$scrollbarWidth > 0 && cqa$thumbGrab >= 0 && button == 0)
                || super.mouseDragged(button, dragX, dragY);
    }

    @Unique
    private boolean cqa$grabScrollbar(MouseButton button) {
        int range = getContentHeight() - height;
        int trackHeight = cqa$trackHeight(height);
        if (cqa$scrollbarWidth == 0 || button != MouseButton.LEFT || range <= 0 || trackHeight <= 1
                || !isMouseOver() || !cqa$isOverTrack()) {
            return false;
        }

        int thumbHeight = cqa$thumbHeight(trackHeight, height);
        int mouseOffset = getMouseY() - getY() - CQA_SCROLLBAR_INSET
                - cqa$thumbOffset(range, trackHeight - thumbHeight);
        if (mouseOffset >= 0 && mouseOffset < thumbHeight) {
            cqa$thumbGrab = mouseOffset;
            return true;
        }
        return false;
    }

    @Unique
    private boolean cqa$isOverTrack() {
        int right = getX() + width;
        return getMouseX() >= right - cqa$scrollbarWidth && getMouseX() < right
                && getMouseY() >= getY() + CQA_SCROLLBAR_INSET
                && getMouseY() < getY() + height - CQA_SCROLLBAR_INSET;
    }

    @Unique
    private static int cqa$trackHeight(int panelHeight) {
        return panelHeight - 2 * CQA_SCROLLBAR_INSET;
    }

    @Unique
    private int cqa$thumbHeight(int trackHeight, int panelHeight) {
        int proportional = (int) ((double) trackHeight * panelHeight / getContentHeight());
        return Math.min(trackHeight - 1, Math.max(8, proportional));
    }

    @Unique
    private int cqa$thumbOffset(int range, int travel) {
        return (int) Math.round(travel * MathHelper.clamp(getScrollY() / range, 0, 1));
    }

    //? if <= 1.20.1 {
    /*@Shadow
    boolean expanded;
    @Unique
    private int cqa$curX;
    @Unique
    private int cqa$prevX;

    @Inject(method = "alignWidgets", at = @At("TAIL"))
    private void onAlign(CallbackInfo ci) {
        if(!QuestAnimationsConfig.CHAPTER_PANEL.get()) return;
        cqa$curX = expanded ? 0 : -width;
    }

    @Override
    public void tick() {
        super.tick();
        if(!QuestAnimationsConfig.CHAPTER_PANEL.get()) return;
        cqa$prevX = cqa$curX;
        if (expanded && cqa$curX < 0) {
            cqa$curX = Math.min(cqa$curX + 40, 0);
        } else if (!expanded && cqa$curX > -width) {
            cqa$curX = Math.max(cqa$curX - 40, -width);
        }
    }

    @Inject(method = "getX", at = @At("HEAD"), cancellable = true)
    public void onGetX(CallbackInfoReturnable<Integer> cir) {
        if(!QuestAnimationsConfig.CHAPTER_PANEL.get()) return;
        cir.setReturnValue(MathHelper.lerp(MinecraftClient.getInstance().getTickDelta(), cqa$prevX, cqa$curX));
    }

    *///?}
}
