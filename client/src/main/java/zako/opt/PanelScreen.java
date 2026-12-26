package zako.opt;

import java.util.Objects;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import zako.opt.gui.FillBatch;

public abstract class PanelScreen extends Screen {
    protected PanelScreen(Component title) {
        super(title);
    }

    protected abstract void draw(Canvas canvas, int i, int i2);

    protected abstract boolean click(double d, double d2, int i);

    protected abstract void drag(double d, double d2);

    protected abstract void release();

    protected boolean escape() {
        return false;
    }

    protected boolean erase(boolean all) {
        return false;
    }

    protected boolean typed(int codepoint) {
        return false;
    }

    protected boolean overScene() {
        return false;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (!this.overScene()) {
            super.extractBackground(graphics, mouseX, mouseY, partialTick);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return !this.overScene();
    }

    @Override
    public void extractRenderState(final GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        this.draw(new Canvas() {
            {
                Objects.requireNonNull(PanelScreen.this);
            }

            @Override
            public void fill(int x0, int y0, int x1, int y1, int argb) {
                graphics.fill(x0, y0, x1, y1, argb);
            }

            @Override
            public void fills(int[] rects, int count) {
                FillBatch.submit(graphics, rects, count);
            }

            @Override
            public void text(Component text, int x, int y, int argb) {
                graphics.text(PanelScreen.this.font, text, x, y, argb, false);
            }

            @Override
            public void text(FormattedCharSequence text, int x, int y, int argb) {
                graphics.text(PanelScreen.this.font, text, x, y, argb, false);
            }

            @Override
            public void text(Component text, int x, int y, int argb, float scale) {
                graphics.pose().pushMatrix();
                graphics.pose().translate(x, y).scale(scale);
                graphics.text(PanelScreen.this.font, text, 0, 0, argb, false);
                graphics.pose().popMatrix();
            }

            @Override
            public void item(Item item, int x, int y, float scale) {
                if (item.builtInRegistryHolder().areComponentsBound()) {
                    graphics.pose().pushMatrix();
                    graphics.pose().translate(x, y).scale(scale);
                    graphics.item(new ItemStack(item), 0, 0);
                    graphics.pose().popMatrix();
                }
            }

            @Override
            public void clip(int x0, int y0, int x1, int y1) {
                graphics.enableScissor(x0, y0, x1, y1);
            }

            @Override
            public void unclip() {
                graphics.disableScissor();
            }
        }, mouseX, mouseY);
    }

    public void drawOver(GuiGraphicsExtractor graphics) {
        if (this.width != graphics.guiWidth() || this.height != graphics.guiHeight()) {
            ScreenInit.init(this, graphics.guiWidth(), graphics.guiHeight());
        }

        this.extractRenderState(graphics, -1, -1, 0.0F);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return this.click(event.x(), event.y(), event.button() == 1 ? 0 : -1) || super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        this.drag(event.x(), event.y());
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        this.release();
        return super.mouseReleased(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == 60) {
            DebugToggle.toggle();
            return true;
        } else {
            return event.isEscape() && this.escape() || event.key() == 42 && this.erase(event.hasControlDown()) ? true : super.keyPressed(event);
        }
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        return this.typed(event.codepoint()) || super.charTyped(event);
    }
}
