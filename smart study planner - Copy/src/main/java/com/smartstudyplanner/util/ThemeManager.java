package com.smartstudyplanner.util;

import java.awt.Color;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages multi-theme presets, semantic colors, typography, and live theme change listeners.
 */
public final class ThemeManager {

    public enum ThemePreset {
        MODERN_INDIGO_LIGHT(
                "Modern Indigo (Light)", false,
                0x6366F1, 0x8B5CF6, 0xF8FAFC, 0xFFFFFF, 0xFFFFFF, 0x1E293B, 0x64748B, 0xE2E8F0
        ),
        MODERN_INDIGO_DARK(
                "Modern Indigo (Dark)", true,
                0x818CF8, 0xA78BFA, 0x0F172A, 0x1E293B, 0x111827, 0xF1F5F9, 0x94A3B8, 0x334155
        ),
        FOREST_SAGE(
                "Forest & Sage (Light)", false,
                0x2E6F40, 0x52796F, 0xF4F7F4, 0xFFFFFF, 0xEAF0EA, 0x1B2A21, 0x52665A, 0xD5E0D7
        ),
        MIDNIGHT_PINE(
                "Midnight Pine (Dark)", true,
                0x4ADE80, 0x34D399, 0x0F1713, 0x18241E, 0x121C17, 0xECFDF5, 0x86EFAC, 0x26382F
        ),
        ACADEMIC_NAVY_GOLD(
                "Academic Navy & Gold", false,
                0x1E3A8A, 0xD97706, 0xF8F7F4, 0xFFFFFF, 0xF1EFEA, 0x1E293B, 0x64748B, 0xE5E2DC
        ),
        WARM_PAPER_TERRACOTTA(
                "Warm Paper & Terracotta", false,
                0xD95D39, 0x2B59C3, 0xF7F6F3, 0xFFFFFF, 0xEFECE6, 0x2F2E2C, 0x78756E, 0xE3DFD7
        );

        private final String displayName;
        private final boolean dark;
        private final Color primary;
        private final Color secondary;
        private final Color background;
        private final Color cardBackground;
        private final Color sidebarBackground;
        private final Color textPrimary;
        private final Color textSecondary;
        private final Color borderColor;

        ThemePreset(String displayName, boolean dark, int primary, int secondary,
                    int background, int cardBackground, int sidebarBackground,
                    int textPrimary, int textSecondary, int borderColor) {
            this.displayName = displayName;
            this.dark = dark;
            this.primary = new Color(primary);
            this.secondary = new Color(secondary);
            this.background = new Color(background);
            this.cardBackground = new Color(cardBackground);
            this.sidebarBackground = new Color(sidebarBackground);
            this.textPrimary = new Color(textPrimary);
            this.textSecondary = new Color(textSecondary);
            this.borderColor = new Color(borderColor);
        }

        public String getDisplayName() {
            return displayName;
        }

        public boolean isDark() {
            return dark;
        }

        public Color getPrimary() {
            return primary;
        }

        public Color getSecondary() {
            return secondary;
        }

        public Color getBackground() {
            return background;
        }

        public Color getCardBackground() {
            return cardBackground;
        }

        public Color getSidebarBackground() {
            return sidebarBackground;
        }

        public Color getTextPrimary() {
            return textPrimary;
        }

        public Color getTextSecondary() {
            return textSecondary;
        }

        public Color getBorderColor() {
            return borderColor;
        }

        /**
         * Resolves a preset from enum name, legacy LIGHT/DARK name, or display name.
         * Defaults safely to FOREST_SAGE when null or unrecognized.
         */
        public static ThemePreset fromName(String name) {
            if (name == null || name.isBlank()) {
                return FOREST_SAGE;
            }
            String normalized = name.trim();
            if ("LIGHT".equalsIgnoreCase(normalized)) {
                return MODERN_INDIGO_LIGHT;
            }
            if ("DARK".equalsIgnoreCase(normalized)) {
                return MODERN_INDIGO_DARK;
            }
            for (ThemePreset preset : values()) {
                if (preset.name().equalsIgnoreCase(normalized)
                        || preset.displayName.equalsIgnoreCase(normalized)) {
                    return preset;
                }
            }
            return FOREST_SAGE;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    public interface ThemeChangeListener {
        void onThemeChanged(ThemePreset preset);
    }

    private static ThemePreset activePreset = ThemePreset.FOREST_SAGE;
    private static final List<ThemeChangeListener> LISTENERS = new ArrayList<>();

    // Shared semantic status colors
    public static final Color SUCCESS = new Color(0x22C55E);
    public static final Color WARNING = new Color(0xF59E0B);
    public static final Color DANGER = new Color(0xEF4444);

    // Typography
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_SMALL_BOLD = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_KPI = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font FONT_TIMER = new Font("Segoe UI", Font.BOLD, 54);

    private ThemeManager() {
    }

    public static ThemePreset getActivePreset() {
        return activePreset;
    }

    public static boolean isDark() {
        return activePreset.isDark();
    }

    public static void setActivePreset(ThemePreset preset) {
        ThemePreset target = preset != null ? preset : ThemePreset.FOREST_SAGE;
        if (activePreset != target) {
            activePreset = target;
            for (ThemeChangeListener listener : List.copyOf(LISTENERS)) {
                listener.onThemeChanged(activePreset);
            }
        }
    }

    public static void addListener(ThemeChangeListener listener) {
        if (listener != null && !LISTENERS.contains(listener)) {
            LISTENERS.add(listener);
        }
    }

    public static void removeListener(ThemeChangeListener listener) {
        LISTENERS.remove(listener);
    }

    public static Color getPrimary() {
        return activePreset.getPrimary();
    }

    public static Color getSecondary() {
        return activePreset.getSecondary();
    }

    public static Color getBackground() {
        return activePreset.getBackground();
    }

    public static Color getCardBackground() {
        return activePreset.getCardBackground();
    }

    public static Color getSidebarBackground() {
        return activePreset.getSidebarBackground();
    }

    public static Color getTextPrimary() {
        return activePreset.getTextPrimary();
    }

    public static Color getTextSecondary() {
        return activePreset.getTextSecondary();
    }

    public static Color getTextMuted() {
        return getTextSecondary();
    }

    public static Color getBorderColor() {
        return activePreset.getBorderColor();
    }

    public static Color getBorder() {
        return getBorderColor();
    }

    public static Color getPrimaryHover() {
        return adjustBrightness(getPrimary(), activePreset.isDark() ? 1.12 : 0.88);
    }

    public static Color getSecondaryHover() {
        return adjustBrightness(getSecondary(), activePreset.isDark() ? 1.12 : 0.88);
    }

    public static Color getPrimarySoft() {
        return blend(getPrimary(), getCardBackground(), activePreset.isDark() ? 0.22 : 0.14);
    }

    public static Color getSurfaceAlt() {
        return blend(getBackground(), getBorderColor(), 0.45);
    }

    private static Color blend(Color a, Color b, double ratioA) {
        double ratioB = 1.0 - ratioA;
        int r = clamp((int) Math.round(a.getRed() * ratioA + b.getRed() * ratioB));
        int g = clamp((int) Math.round(a.getGreen() * ratioA + b.getGreen() * ratioB));
        int bl = clamp((int) Math.round(a.getBlue() * ratioA + b.getBlue() * ratioB));
        return new Color(r, g, bl);
    }

    private static Color adjustBrightness(Color c, double factor) {
        int r = clamp((int) Math.round(c.getRed() * factor));
        int g = clamp((int) Math.round(c.getGreen() * factor));
        int b = clamp((int) Math.round(c.getBlue() * factor));
        return new Color(r, g, b);
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
