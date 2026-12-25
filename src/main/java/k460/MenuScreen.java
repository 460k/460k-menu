package k460;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

public class MenuScreen extends Screen {
    private static final FontDescription FONT =
            new FontDescription.Resource(Identifier.fromNamespaceAndPath("k460", "poppins"));
    private static final int GRAY = 0xFF9A9EA6, WHITE = 0xFFFFFFFF, BOX = 0x66101318;

    public MenuScreen() { super(Component.literal("460k's Client")); }

    // The layout is drawn on a canvas 321 units tall, then scaled to the window
    private float scale() { return height / 321f; }
    private int right() { return (int) (width / scale()); }

    private Component text(String s) {
        return Component.literal(s).withStyle(st -> st.withFont(FONT));
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        double mx = mouseX / scale(), my = mouseY / scale();
        int r = right();
        g.fill(0, 0, width, height, 0x99050A14);
        g.pose().pushMatrix();
        g.pose().scale(scale(), scale());

        g.pose().pushMatrix();
        g.pose().translate(30, 45);
        g.pose().scale(3, 3);
        g.drawString(font, text("460k"), 0, 0, WHITE, false);
        g.pose().popMatrix();

        String[] items = {"SINGLEPLAYER", "MULTIPLAYER", "QUIT GAME"};
        for (int i = 0; i < items.length; i++) {
            int y = 123 + i * 22;
            g.drawString(font, text(items[i]), 36, y, in(mx, my, 36, y - 4, 90, 18) ? WHITE : GRAY, false);
        }

        String name = minecraft.getUser().getName();
        g.fill(r - 126, 10, r - 60, 30, BOX);
        g.fill(r - 124, 12, r - 108, 28, 0xFFDDDDDD);
        g.drawString(font, text(name.substring(0, 1)), r - 119, 16, 0xFF202020, false);
        g.drawString(font, text(font.plainSubstrByWidth(name, 40)), r - 104, 16, WHITE, false);

        icon(g, "HUD", r - 56, mx, my);
        icon(g, "\u2699", r - 30, mx, my);

        g.drawString(font, text("460k's Client 1.21.11"), 14, 303, GRAY, false);
        g.pose().popMatrix();
    }

    private void icon(GuiGraphics g, String s, int x, double mx, double my) {
        g.fill(x, 10, x + 22, 30, in(mx, my, x, 10, 22, 20) ? 0xAA303640 : BOX);
        g.drawCenteredString(font, text(s), x + 11, 16, WHITE);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
        if (e.button() != 0) return false;
        double mx = e.x() / scale(), my = e.y() / scale();
        int r = right();
        if (in(mx, my, 36, 119, 90, 18)) minecraft.setScreen(new SelectWorldScreen(this));
        else if (in(mx, my, 36, 141, 90, 18)) minecraft.setScreen(new JoinMultiplayerScreen(this));
        else if (in(mx, my, 36, 163, 90, 18)) minecraft.stop();
        else if (in(mx, my, r - 56, 10, 22, 20)) openHudEditor();
        else if (in(mx, my, r - 30, 10, 22, 20)) minecraft.setScreen(new OptionsScreen(this, minecraft.options));
        else return false;
        return true;
    }

    private void openHudEditor() {
        try {
            Class<?> c = Class.forName("org.polyfrost.oneconfig.api.hud.v1.HudManager");
            c.getMethod("openEditor").invoke(c.getField("INSTANCE").get(null));
        } catch (ReflectiveOperationException ex) {
            ex.printStackTrace();
        }
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
