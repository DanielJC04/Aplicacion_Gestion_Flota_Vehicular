package com.mycompany.javafx;

import javafx.scene.Scene;

public class ThemeManager {
    public static void setDark(boolean d) {
        // no-op: dark mode removed
    }

    public static boolean isDark() {
        return false;
    }

    public static String getCssPath() {
        return "/styles/style_light.css";
    }

    public static void applyToScene(Scene scene) {
        if (scene == null)
            return;
        try {
            scene.getStylesheets().clear();
            String css = getCssPath();
            if (ThemeManager.class.getResource(css) != null) {
                scene.getStylesheets().add(ThemeManager.class.getResource(css).toExternalForm());
            }
        } catch (Exception ex) {
            // ignore
        }
    }
}
