import java.awt.Color;

public class ThemeManager {

    // A blueprint for one color theme
    public static class Theme {
        public final String name;
        public final Color bg;
        public final Color card;
        public final Color primary;
        public final Color text;
        public final Color mutedText;
        public final Color border;

        public Theme(String name, String bg, String card, String primary,
                     String text, String mutedText, String border) {
            this.name = name;
            this.bg = Color.decode(bg);
            this.card = Color.decode(card);
            this.primary = Color.decode(primary);
            this.text = Color.decode(text);
            this.mutedText = Color.decode(mutedText);
            this.border = Color.decode(border);
        }

        @Override
        public String toString() {
            return name; // So dropdowns/menus display the theme's name cleanly
        }
    }

    // Available themes the user can choose from
    public static final Theme LIGHT_BLUE = new Theme(
        "Light Blue",
        "#F4F6F9", "#FFFFFF", "#2563EB", "#1E293B", "#64748B", "#CBD5E1"
    );

    public static final Theme DARK_MODE = new Theme(
        "Dark Mode",
        "#0F172A", "#1E293B", "#3B82F6", "#F1F5F9", "#94A3B8", "#334155"
    );

    public static final Theme EMERALD = new Theme(
        "Emerald Green",
        "#F0FDF4", "#FFFFFF", "#059669", "#14532D", "#4D7C0F", "#BBF7D0"
    );

    public static final Theme[] ALL_THEMES = { LIGHT_BLUE, DARK_MODE, EMERALD };
}
