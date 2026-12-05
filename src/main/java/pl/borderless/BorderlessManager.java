package pl.borderless;

import net.minecraft.client.Minecraft;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;

import java.lang.reflect.Method;

/**
 * Borderless fullscreen: okno bez ramki o rozmiarze pulpitu (jak w Lunar Client).
 * Wywolywane z haka wstrzyknietego na poczatek Minecraft.toggleFullscreen (klawisz F11).
 */
public final class BorderlessManager {

    private static boolean active = false;
    private static int prevWidth, prevHeight, prevX, prevY;

    private BorderlessManager() {}

    /** @return true = obsluzone (anuluj vanillowy F11), false = pozwol vanilli dzialac. */
    public static boolean onToggle() {
        try {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.isFullScreen()) return false; // wyjscie z prawdziwego fullscreena zrobi vanilla
            if (!active) enable(mc); else disable(mc);
            return true;
        } catch (Throwable t) {
            System.out.println("[Borderless] Borderless: blad, wracam do vanilli");
            t.printStackTrace();
            return false;
        }
    }

    private static void enable(Minecraft mc) throws Exception {
        prevWidth = Display.getWidth();
        prevHeight = Display.getHeight();
        prevX = Display.getX();
        prevY = Display.getY();

        DisplayMode desktop = Display.getDesktopDisplayMode();
        System.setProperty("org.lwjgl.opengl.Window.undecorated", "true");
        Display.setLocation(0, 0);
        Display.setDisplayMode(desktop); // LWJGL odtwarza okno -> tym razem bez ramki
        active = true;
        afterWindowChange(mc);
        System.out.println("[Borderless] Borderless ON " + desktop.getWidth() + "x" + desktop.getHeight());
    }

    private static void disable(Minecraft mc) throws Exception {
        System.setProperty("org.lwjgl.opengl.Window.undecorated", "false");
        Display.setLocation(prevX, prevY);
        Display.setDisplayMode(new DisplayMode(prevWidth, prevHeight));
        active = false;
        afterWindowChange(mc);
        System.out.println("[Borderless] Borderless OFF " + prevWidth + "x" + prevHeight);
    }

    private static void afterWindowChange(Minecraft mc) {
        Display.setVSyncEnabled(mc.gameSettings.enableVsync);
        mc.displayWidth = Display.getWidth();
        mc.displayHeight = Display.getHeight();
        resize(mc, mc.displayWidth, mc.displayHeight);
        if (mc.inGameHasFocus) Mouse.setGrabbed(true);
    }

    /** Minecraft.resize(int,int) jest prywatne - wolamy przez refleksje (nazwa dev lub SRG). */
    private static void resize(Minecraft mc, int w, int h) {
        for (String n : new String[]{"resize", "func_71370_a"}) {
            try {
                Method m = Minecraft.class.getDeclaredMethod(n, int.class, int.class);
                m.setAccessible(true);
                m.invoke(mc, w, h);
                return;
            } catch (NoSuchMethodException ignored) {
            } catch (Throwable t) {
                t.printStackTrace();
                return;
            }
        }
        System.out.println("[Borderless] Nie znaleziono Minecraft.resize");
    }
}
