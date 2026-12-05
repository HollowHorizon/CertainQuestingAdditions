package ru.hollowhorizon.additions.questing.mixins;

//? if =1.20.1 {
/*import dev.ftb.mods.ftblibrary.ui.ContextMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = ContextMenu.class, remap = false)
abstract class ContextMenuMixin {
    @Shadow private int maxRows;
    @Shadow private int nColumns;

    @ModifyArg(method = "alignWidgets", at = @At(value = "INVOKE",
            target = "Ljava/lang/Math;max(II)I", ordinal = 1), index = 1)
    private int cqa$columnsForRowLimit(int original) {
        return cqa$divideWidgetCount(maxRows);
    }

    @ModifyVariable(method = "alignWidgets", at = @At("STORE"), index = 3)
    private int cqa$rowsPerColumn(int original) {
        return cqa$divideWidgetCount(nColumns);
    }

    private int cqa$divideWidgetCount(int divisor) {
        int count = ((ContextMenu) (Object) this).getWidgets().size();
        return (count + divisor - 1) / divisor;
    }
}
*///?}
