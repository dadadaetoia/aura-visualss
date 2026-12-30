package dev.aura;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class MenuScreen extends Screen {
    private static final int W = 150, ROW = 15;
    private Module binding;

    MenuScreen() {
        super(Text.literal("Aura"));
    }

    private int rows() {
        return (Aura.MODULES.size() + 2) / 3;
    }

    private float scale() {
        return Math.min(1f, Math.min(width / (W * 3 + 8f), height / (rows() * ROW + 56f)));
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        int x = width / 2 - W * 3 / 2, y = height / 2 - rows() * ROW / 2;
        float s = scale();
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(width / 2f, height / 2f);
        ctx.getMatrices().scale(s, s);
        ctx.getMatrices().translate(-width / 2f, -height / 2f);
        mx = (int) ((mx - width / 2f) / s + width / 2f);
        my = (int) ((my - height / 2f) / s + height / 2f);
        ctx.fill(x, y - 24, x + W * 3, y + rows() * ROW + 24, 0xE0101018);
        ctx.fill(x, y - 24, x + W * 3, y - 22, Aura.accent(0));
        ctx.drawCenteredTextWithShadow(textRenderer, "AURA VISUALS", width / 2, y - 15, Aura.accent(1));
        for (int i = 0; i < Aura.MODULES.size(); i++) {
            Module m = Aura.MODULES.get(i);
            int cx = x + i / rows() * W, cy = y + i % rows() * ROW;
            if (mx >= cx && mx < cx + W && my >= cy && my < cy + ROW) ctx.fill(cx + 4, cy, cx + W - 4, cy + ROW - 1, 0x30FFFFFF);
            if (m.on) ctx.fill(cx + 4, cy, cx + 6, cy + ROW - 1, Aura.accent(i));
            ctx.drawTextWithShadow(textRenderer, m.name, cx + 11, cy + 4, m.on ? 0xFFFFFFFF : 0xFF808090);
            String key = binding == m ? "[...]" : "[" + Aura.keyName(m.key) + "]";
            ctx.drawTextWithShadow(textRenderer, key, cx + W - 8 - textRenderer.getWidth(key), cy + 4, 0xFFA0A0C0);
        }
        ctx.drawCenteredTextWithShadow(textRenderer, "ЛКМ вкл/выкл | ПКМ бинд",
                width / 2, y + rows() * ROW + 10, 0xFF707080);
        ctx.getMatrices().popMatrix();
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int x = width / 2 - W * 3 / 2, y = height / 2 - rows() * ROW / 2;
        double px = (click.x() - width / 2f) / scale() + width / 2f;
        double py = (click.y() - height / 2f) / scale() + height / 2f;
        int col = (int) Math.floor((px - x) / W), row = (int) Math.floor((py - y) / ROW);
        int index = col * rows() + row;
        if (col >= 0 && col < 3 && row >= 0 && row < rows() && index < Aura.MODULES.size()) {
            Module m = Aura.MODULES.get(index);
            if (click.button() == 0) Aura.toggle(m);
            else if (click.button() == 1) binding = m;
            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (binding != null) {
            int key = input.key();
            binding.key = key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_DELETE ? 0 : key;
            binding.wasDown = true;
            binding = null;
            Aura.save();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
