package isi.groupe1.chatisi.utils;

import javafx.scene.Parent;
import javafx.scene.Scene;
import java.net.URL;

public class ThemeManager {
    public static final String LIGHT_THEME = "/isi/groupe1/chatisi/css/light-theme.css";
    public static final String DARK_THEME = "/isi/groupe1/chatisi/css/dark-theme.css";

    private static boolean isDarkMode = false;

    public static void applyTheme(Parent root) {
        if (root == null) return;
        
        // Remove both themes to avoid conflicts
        String lightUrl = getResource(LIGHT_THEME);
        String darkUrl = getResource(DARK_THEME);
        
        if (lightUrl != null) root.getStylesheets().remove(lightUrl);
        if (darkUrl != null) root.getStylesheets().remove(darkUrl);
        
        // Add current theme
        String currentThemeUrl = isDarkMode ? darkUrl : lightUrl;
        if (currentThemeUrl != null && !root.getStylesheets().contains(currentThemeUrl)) {
            root.getStylesheets().add(currentThemeUrl);
        }
    }
    
    public static void applyTheme(Scene scene) {
        if (scene == null) return;
        
        String lightUrl = getResource(LIGHT_THEME);
        String darkUrl = getResource(DARK_THEME);
        
        if (lightUrl != null) scene.getStylesheets().remove(lightUrl);
        if (darkUrl != null) scene.getStylesheets().remove(darkUrl);
        
        String currentThemeUrl = isDarkMode ? darkUrl : lightUrl;
        if (currentThemeUrl != null && !scene.getStylesheets().contains(currentThemeUrl)) {
            scene.getStylesheets().add(currentThemeUrl);
        }
    }

    public static void toggleTheme(Parent root) {
        isDarkMode = !isDarkMode;
        applyTheme(root);
    }
    
    public static void toggleTheme(Scene scene) {
        isDarkMode = !isDarkMode;
        applyTheme(scene);
    }
    
    public static boolean isDarkMode() {
        return isDarkMode;
    }
    
    private static String getResource(String path) {
        URL url = ThemeManager.class.getResource(path);
        return url != null ? url.toExternalForm() : null;
    }
}
