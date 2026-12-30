package dev.aura;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class Aura implements ClientModInitializer {
    public static final Module HUD = new Module("HUD", 0);
    public static final Module TARGET_HUD = new Module("TargetHUD", 0);
    public static final Module TARGET_ESP = new Module("TargetESP", 0);
    public static final Module ARMOR = new Module("ArmorHUD", 0);
    public static final Module CIRCLES = new Module("JumpCircles", 0);
    public static final Module TRAILS = new Module("Trails", 0);
    public static final Module HIT = new Module("HitParticles", 0);
    public static final Module DAMAGE = new Module("DamageNumbers", 0);
    public static final Module KEYS = new Module("Keystrokes", 0);
    public static final Module EFFECTS = new Module("EffectsHUD", 0);
    public static final Module TOTEMS = new Module("TotemCounter", 0);
    public static final Module EAT = new Module("AutoEat", 0);
    public static final Module RESPAWN = new Module("AutoRespawn", 0);
    public static final Module SCROLLER = new Module("ItemScroller", 0);
    public static final Module HANDS = new Module("HandAnimation", 0);
    public static final Module TRAJECTORY = new Module("Trajectory", 0);
    public static final Module NIGHT = new Module("Night", 0);
    public static final Module SUNSET = new Module("Sunset", 0);
    public static final Module CLEAR = new Module("ClearWeather", 0);
    public static final Module RAIN = new Module("Rain", 0);
    public static final Module RECONNECT = new Module("AutoReconnect", 0);
    public static final Module ZOOM = new Module("Zoom", 0);
    public static final Module BRIGHT = new Module("Fullbright", 0);
    public static final Module SATURATION = new Module("SaturationHUD", 0);
    public static final Module DEATH = new Module("DeathMarker", 0);
    public static final Module SOUND = new Module("HitSound", 0);
    public static final Module CROSS = new Module("Crosshair", 0);
    public static final Module LEAVE = new Module("AutoLeave", 0);
    public static final Module STREAMER = new Module("StreamerMode", 0);
    public static final Module HOTKEYS = new Module("HotKeys", 0);
    public static final Module BOXES = new Module("HitboxCustom", 0);
    public static final Module COOLDOWNS = new Module("CooldownsHUD", 0);
    public static final Module POSITION = new Module("Position", 0);
    public static final Module CHINA = new Module("ChinaHat", 0);
    public static final Module WINTER = new Module("Winter", 0);
    public static final List<Module> MODULES = List.of(HUD,
            TARGET_HUD, TARGET_ESP, ARMOR, CIRCLES, TRAILS,
            HIT, DAMAGE, KEYS, EFFECTS, TOTEMS, EAT, RESPAWN, SCROLLER,
            HANDS, TRAJECTORY, NIGHT, SUNSET, CLEAR, RAIN, RECONNECT,
            ZOOM, BRIGHT, SATURATION, DEATH, SOUND, CROSS, LEAVE, STREAMER, HOTKEYS,
            BOXES, COOLDOWNS, POSITION, CHINA, WINTER);
    private static boolean menuWasDown;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("aura.properties");

    @Override
    public void onInitializeClient() {
        HUD.on = true;
        SCROLLER.on = true;
        load();
        Visuals.register();
        ClientTickEvents.END_CLIENT_TICK.register(Aura::tick);
        HudElementRegistry.addLast(Identifier.of("aura", "hud"), (ctx, counter) -> drawHud(ctx));
    }

    static boolean down(MinecraftClient mc, int key) {
        return key > 0 && InputUtil.isKeyPressed(mc.getWindow(), key);
    }

    private static void tick(MinecraftClient mc) {
        if (mc.currentScreen instanceof net.minecraft.client.gui.screen.TitleScreen) mc.setScreen(new AuraTitleScreen());
        boolean free = mc.currentScreen == null && mc.player != null;
        for (Module m : MODULES) {
            boolean d = down(mc, m.key);
            if (free && d && !m.wasDown) toggle(m);
            m.wasDown = d;
        }
        boolean menu = down(mc, GLFW.GLFW_KEY_RIGHT_CONTROL);
        if (free && menu && !menuWasDown) mc.setScreen(new MenuScreen());
        menuWasDown = menu;
        More.always(mc);
        Extra.always(mc);
        Reconnect.tick(mc);
        Scroller.tick(mc);
        if (!free) return;
        Extra.tick(mc);
        Cosmetics.tick(mc);
        World.tick(mc);

        Visuals.tick(mc);
    }

    static void toggle(Module m) {
        m.on = !m.on;
        if (m.on) {
            if (m == NIGHT) SUNSET.on = false;
            if (m == SUNSET) NIGHT.on = false;
            if (m == CLEAR) RAIN.on = false;
            if (m == RAIN) CLEAR.on = false;
        }
        save();
    }

    static String keyName(int key) {
        return key <= 0 ? "-" : InputUtil.Type.KEYSYM.createFromCode(key).getLocalizedText().getString();
    }

    static int accent(int i) {
        float t = (System.currentTimeMillis() % 3000) / 3000f;
        float w = (float) (Math.sin((t + i * 0.12f) * Math.PI * 2) + 1) / 2;
        int r = (int) (120 + w * -80), g = (int) (90 + w * 130), b = 255;
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    private static void drawHud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        if (WINTER.on) {
            int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
            ctx.fillGradient(0, 0, w, h / 6, 0x50CFE8FF, 0x00CFE8FF);
            ctx.fillGradient(0, h - h / 6, w, h, 0x00CFE8FF, 0x50CFE8FF);
        }
        Visuals.draw(ctx, mc);
        Extra.draw(ctx, mc);
        More.draw(ctx, mc);
        Cosmetics.draw(ctx, mc);
        if (!HUD.on) return;
        var font = mc.textRenderer;
        String title = "AURA  |  " + mc.getCurrentFps() + " fps  |  "
                + String.format("%.0f %.0f %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
        if (STREAMER.on) title = "AURA  |  " + mc.getCurrentFps() + " fps";
        ctx.fill(4, 4, 14 + font.getWidth(title), 20, 0xB0101018);
        ctx.fill(4, 4, 14 + font.getWidth(title), 5, accent(0));
        ctx.drawTextWithShadow(font, title, 9, 9, 0xFFFFFFFF);

        int y = 4, i = 0, right = ctx.getScaledWindowWidth() - 4;
        for (Module m : MODULES) {
            if (!m.on || m == HUD) continue;
            int x = right - font.getWidth(m.name) - 9;
            ctx.fill(x, y, right, y + 13, 0xB0101018);
            ctx.fill(right - 2, y, right, y + 13, accent(i));
            ctx.drawTextWithShadow(font, m.name, x + 4, y + 3, accent(i++));
            y += 13;
        }
    }

    static void save() {
        Properties p = new Properties();
        for (Module m : MODULES) p.setProperty(m.name, m.key + "," + m.on);
        try (Writer w = Files.newBufferedWriter(FILE)) {
            p.store(w, "Aura");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader r = Files.newBufferedReader(FILE)) {
            Properties p = new Properties();
            p.load(r);
            for (Module m : MODULES) {
                String[] v = p.getProperty(m.name, m.key + "," + m.on).split(",");
                m.key = Integer.parseInt(v[0]);
                m.on = Boolean.parseBoolean(v[1]);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
