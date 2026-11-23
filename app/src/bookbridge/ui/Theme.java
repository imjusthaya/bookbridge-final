package bookbridge.ui;

import java.awt.Color;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;
import javax.imageio.ImageIO;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import javax.swing.UIManager;
import javax.swing.UIManager.LookAndFeelInfo;
import javax.swing.plaf.FontUIResource;

/**
 * Every colour and font of the BookBridge look lives here, so the whole program can be
 * re-coloured by changing this one file. Brand colours follow the FEU palette.
 */
public final class Theme {
    private Theme() { }

    // ---- brand (FEU)
    static final Color GREEN = new Color(0x009900);         // brand green: cards, accents, charts
    static final Color GREEN_DARK = new Color(0x007A00);    // buttons and small text on white (readable)
    static final Color GREEN_DARKER = new Color(0x006100);  // button hover
    static final Color GOLD = new Color(0xFFC20E);          // brand gold: highlights, accent buttons
    static final Color GOLD_DARK = new Color(0xE0A800);     // gold hover

    // ---- surfaces and text
    static Color BG = new Color(0xF4F7F4);            // page background
    static Color CARD = Color.WHITE;
    static Color LINE = new Color(0xDCE5DD);          // thin borders
    static Color LINE_STRONG = new Color(0xB9C7BC);   // field borders
    static Color INK = new Color(0x16231A);           // main text
    static Color MUTED = new Color(0x5B6B60);         // secondary text
    static Color ZEBRA = new Color(0xF8FBF8);         // alternate table rows
    static Color SELECTION = new Color(0xCFEBCF);     // selected table row
    static Color HEADER_BG = new Color(0xEEF4EE);     // table header
    static Color HOVER = new Color(0xEAF1EB);         // hover on light surfaces

    // ---- sidebar
    static Color SIDEBAR = new Color(0x0F2A18);
    static Color SIDEBAR_HOVER = new Color(0x1A3A25);
    static Color SIDEBAR_ACTIVE = new Color(0x22492F);
    static Color SIDEBAR_TEXT = new Color(0xC9D8CD);

    // ---- status colours
    static final Color RED = new Color(0xC62828);
    static final Color RED_DARK = new Color(0x9B1C1C);
    static Color DEEP_GREEN = new Color(0x1D4D2B);    // dashboard "Active loans" card

    // ---- extra colours that change with the mode
    static final Color INK_ON_GOLD = new Color(0x16231A);   // dark text that stays dark in both modes
    static Color FOOTER = new Color(0xE9EEE9);
    static Color DISABLED_FILL = new Color(0xE3E8E4);
    static Color DISABLED_TEXT = new Color(0x93A097);

    // ---- light / dark mode
    private static final String PREF_KEY = "darkMode";
    private static boolean dark;

    static boolean isDark() {
        return dark;
    }

    /** Switches the palette, remembers the choice for next time, and re-applies the look. */
    static void setDark(boolean value) {
        dark = value;
        applyPalette();
        try {
            Preferences.userRoot().node("bookbridge_ui").putBoolean(PREF_KEY, value);
        } catch (RuntimeException problem) {
            // the choice just isn't remembered; the program still works
        }
        install();
    }

    /** Reads the remembered choice (light if there is none). Call once at start-up, before install(). */
    public static void loadSavedMode() {
        try {
            dark = Preferences.userRoot().node("bookbridge_ui").getBoolean(PREF_KEY, false);
        } catch (RuntimeException problem) {
            dark = false;
        }
        applyPalette();
    }

    private static void applyPalette() {
        if (dark) {
            BG = new Color(0x171719);
            CARD = new Color(0x1F1F22);
            LINE = new Color(0x2E2E33);
            LINE_STRONG = new Color(0x46464D);
            INK = new Color(0xEDEDEF);
            MUTED = new Color(0xA1A1A9);
            ZEBRA = new Color(0x1B1B1E);
            SELECTION = new Color(0x2A4A35);
            HEADER_BG = new Color(0x262629);
            HOVER = new Color(0x2B2B30);
            SIDEBAR = new Color(0x0A1710);
            SIDEBAR_HOVER = new Color(0x14261B);
            SIDEBAR_ACTIVE = new Color(0x1D3A28);
            SIDEBAR_TEXT = new Color(0xC9D8CD);
            DEEP_GREEN = new Color(0x25663C);
            FOOTER = new Color(0x111113);
            DISABLED_FILL = new Color(0x2A2A2E);
            DISABLED_TEXT = new Color(0x75757D);
        } else {
            BG = new Color(0xF4F7F4);
            CARD = Color.WHITE;
            LINE = new Color(0xDCE5DD);
            LINE_STRONG = new Color(0xB9C7BC);
            INK = new Color(0x16231A);
            MUTED = new Color(0x5B6B60);
            ZEBRA = new Color(0xF8FBF8);
            SELECTION = new Color(0xCFEBCF);
            HEADER_BG = new Color(0xEEF4EE);
            HOVER = new Color(0xEAF1EB);
            SIDEBAR = new Color(0x0F2A18);
            SIDEBAR_HOVER = new Color(0x1A3A25);
            SIDEBAR_ACTIVE = new Color(0x22492F);
            SIDEBAR_TEXT = new Color(0xC9D8CD);
            DEEP_GREEN = new Color(0x1D4D2B);
            FOOTER = new Color(0xE9EEE9);
            DISABLED_FILL = new Color(0xE3E8E4);
            DISABLED_TEXT = new Color(0x93A097);
        }
    }

    /** {background, text} colours of a status pill: kind is "good", "warn", "bad", "info" or anything else. */
    static Color[] pill(String kind) {
        if (dark) {
            return switch (kind) {
                case "good" -> new Color[] {new Color(0x1F4A2B), new Color(0x8FE0A0)};
                case "warn" -> new Color[] {new Color(0x4D4010), new Color(0xFFD866)};
                case "bad" -> new Color[] {new Color(0x562020), new Color(0xFFA8A8)};
                case "info" -> new Color[] {new Color(0x1F3A56), new Color(0x9CC8F5)};
                default -> new Color[] {new Color(0x2B3630), new Color(0xB4C3B9)};
            };
        }
        return switch (kind) {
            case "good" -> new Color[] {new Color(0xDFF3DF), new Color(0x0A6B0A)};
            case "warn" -> new Color[] {new Color(0xFFF0BD), new Color(0x7A5A00)};
            case "bad" -> new Color[] {new Color(0xFBE0E0), new Color(0x9B1C1C)};
            case "info" -> new Color[] {new Color(0xDDEBFA), new Color(0x1B4F8A)};
            default -> new Color[] {new Color(0xE6EAE7), new Color(0x4F5C54)};
        };
    }

    // ---- application icon (light and dark versions)

    /** The icon for the current mode, or null if the file is missing. */
    static BufferedImage appIcon() {
        String name = dark ? "icon_dark.png" : "icon_light.png";
        try (InputStream stream = Theme.class.getResourceAsStream(name)) {
            return stream == null ? null : ImageIO.read(stream);
        } catch (IOException problem) {
            return null;
        }
    }

    /** Several sizes for the window and task bar. Empty list if the icon file is missing. */
    static List<Image> windowIcons() {
        List<Image> list = new ArrayList<>();
        BufferedImage icon = appIcon();
        if (icon != null) {
            for (int size : new int[] {256, 64, 32, 16}) {
                list.add(icon.getScaledInstance(size, size, Image.SCALE_SMOOTH));
            }
        }
        return list;
    }

    static final String APP_VERSION = "Version 1.2.2";
    static final String RIGHTS = "© 2026 BookBridge. All rights reserved.";

    private static final String FAMILY = pickFamily();

    /** The first nice font this computer has; Java falls back to its default if none is found. */
    private static String pickFamily() {
        Set<String> available = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String name : new String[] {"Segoe UI", "Inter", "Helvetica Neue", "Roboto", "Arial"}) {
            if (available.contains(name)) return name;
        }
        return Font.SANS_SERIF;
    }

    static Font font(int style, int size) {
        return new Font(FAMILY, style, size);
    }

    /** Sets the colours and fonts and switches on the Nimbus look (a modern look that ships with Java). */
    public static void install() {
        UIManager.put("nimbusBase", GREEN_DARK);
        UIManager.put("nimbusBlueGrey", dark ? new Color(0x3A4A41) : new Color(0xA9BBAE));
        UIManager.put("control", BG);
        UIManager.put("nimbusLightBackground", CARD);
        UIManager.put("text", INK);
        UIManager.put("nimbusDisabledText", DISABLED_TEXT);
        UIManager.put("info", CARD);
        UIManager.put("menu", CARD);
        UIManager.put("nimbusSelectionBackground", GREEN_DARK);
        UIManager.put("nimbusFocus", GOLD);
        UIManager.put("nimbusBorder", LINE_STRONG);
        UIManager.put("defaultFont", new FontUIResource(font(Font.PLAIN, 14)));
        try {
            for (LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException problem) {
            System.err.println("Nimbus look not available; using the default look.");
        }
    }
}
