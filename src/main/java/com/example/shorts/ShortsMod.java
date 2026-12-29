package com.example.shorts;

import de.keksuccino.rinku.Rinku;
import de.keksuccino.rinku.RinkuBrowser;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import org.lwjgl.glfw.GLFW;

public class ShortsMod implements ClientModInitializer {
    static RinkuBrowser browser;
    static boolean hud = false;

    private static final KeyMapping.Category CATEGORY =
        KeyMapping.Category.register(Identifier.fromNamespaceAndPath("mcshorts", "main"));

    private static KeyMapping key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(
            new KeyMapping(name, InputConstants.Type.KEYSYM, code, CATEGORY));
    }

    @Override
    public void onInitializeClient() {
        KeyMapping open = key("Open Shorts", GLFW.GLFW_KEY_Y);
        KeyMapping mini = key("Toggle mini player", GLFW.GLFW_KEY_U);
        KeyMapping next = key("Next Short", GLFW.GLFW_KEY_PAGE_DOWN);
        KeyMapping prev = key("Previous Short", GLFW.GLFW_KEY_PAGE_UP);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) if (ready(mc)) mc.setScreen(new ShortsScreen());
            while (mini.consumeClick()) if (ready(mc)) hud = !hud;
            while (next.consumeClick()) scroll(-1);
            while (prev.consumeClick()) scroll(1);
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("mcshorts", "mini"), (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (!hud || browser == null || mc.screen != null) return;
            int h = g.guiHeight() / 2;
            int w = h * 3 / 5;
            draw(g, g.guiWidth() - w - 8, 8, w, h);
        });
    }

    // Creates the browser once and keeps it, so your place in the feed is saved.
    static boolean ready(Minecraft mc) {
        if (!Rinku.isInitialized()) {
            if (mc.player != null) mc.player.displayClientMessage(
                Component.literal("Browser is still loading, try again shortly"), true);
            return false;
        }
        if (browser == null) {
            browser = Rinku.createBrowser("https://www.youtube.com/shorts", false);
            int h = mc.getWindow().getHeight();
            browser.resize(h * 3 / 5, h);
        }
        return true;
    }

    static void scroll(int direction) {
        if (browser == null) return;
        int h = Minecraft.getInstance().getWindow().getHeight();
        browser.sendMouseWheel(h * 3 / 10, h / 2, direction, 0);
    }

    static void draw(GuiGraphics g, int x, int y, int w, int h) {
        if (!browser.isTextureReady()) return;
        g.blit(RenderPipelines.GUI_TEXTURED, browser.getTextureIdentifier(),
            x, y, 0, 0, w, h, w, h);
    }
}
