package zako.opt.mixin.block;

import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.block.entity.SignText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import zako.opt.block.SignWidths;

@Mixin(SignText.class)
public class SignTextWidthsMixin implements SignWidths {
    @Unique
    private final FormattedCharSequence[] zakoopt$measured = new FormattedCharSequence[4];
    @Unique
    private final int[] zakoopt$widths = new int[4];
    @Unique
    private int zakoopt$next;

    @Override
    public int zakoopt$width(FormattedCharSequence text) {
        for (int i = 0; i < 4; i++) {
            if (this.zakoopt$measured[i] == text) {
                return this.zakoopt$widths[i];
            }
        }

        return -1;
    }

    @Override
    public void zakoopt$width(FormattedCharSequence text, int width) {
        this.zakoopt$measured[this.zakoopt$next] = text;
        this.zakoopt$widths[this.zakoopt$next] = width;
        this.zakoopt$next = this.zakoopt$next + 1 & 3;
    }
}
