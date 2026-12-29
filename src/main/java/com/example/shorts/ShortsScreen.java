package com.example.shorts;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

import static com.example.shorts.ShortsMod.browser;

public class ShortsScreen extends Screen {
    public ShortsScreen() { super(Component.literal("Shorts")); }

    private int viewW() { return height * 3 / 5; }
    private int left() { return (width - viewW()) / 2; }
    private int bx(double x) { return (int) ((x - left()) * minecraft.getWindow().getGuiScale()); }
    private int by(double y) { return (int) (y * minecraft.getWindow().getGuiScale()); }

    @Override
    protected void init() {
        browser.resize(bx(left() + viewW()), by(height));
        browser.setFocus(true);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        ShortsMod.draw(g, left(), 0, viewW(), height);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
        browser.sendMousePress(bx(e.x()), by(e.y()), e.button());
        browser.setFocus(true);
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent e) {
        browser.sendMouseRelease(bx(e.x()), by(e.y()), e.button());
        return true;
    }

    @Override
    public void mouseMoved(double x, double y) { browser.sendMouseMove(bx(x), by(y)); }

    @Override
    public boolean mouseScrolled(double x, double y, double sx, double sy) {
        browser.sendMouseWheel(bx(x), by(y), sy, 0);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent e) {
        if (e.key() == 256) { onClose(); return true; } // Esc
        browser.sendKeyPress(e.key(), e.scancode(), e.modifiers());
        return true;
    }

    @Override
    public boolean keyReleased(KeyEvent e) {
        browser.sendKeyRelease(e.key(), e.scancode(), e.modifiers());
        return true;
    }

    @Override
    public boolean charTyped(CharacterEvent e) {
        for (char c : Character.toChars(e.codepoint())) browser.sendKeyTyped(c, e.modifiers());
        return true;
    }

    // Closing with the mini player off leaves the page loaded, so pause the video.
    @Override
    public void removed() {
        browser.setFocus(false);
        if (!ShortsMod.hud) browser.executeJavaScript(
            "document.querySelectorAll('video').forEach(v=>v.pause())", browser.getURL(), 0);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
