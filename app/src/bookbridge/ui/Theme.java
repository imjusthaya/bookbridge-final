package bookbridge.ui;

import java.awt.Color;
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
    static final Color BG = new Color(0xF4F7F4);            // page background
    static final Color CARD = Color.WHITE;
    static final Color LINE = new Color(0xDCE5DD);          // thin borders
    static final Color LINE_STRONG = new Color(0xB9C7BC);   // field borders
    static final Color INK = new Color(0x16231A);           // main text
    static final Color MUTED = new Color(0x5B6B60);         // secondary text
    static final Color ZEBRA = new Color(0xF8FBF8);         // alternate table rows
    static final Color SELECTION = new Color(0xCFEBCF);     // selected table row
    static final Color HEADER_BG = new Color(0xEEF4EE);     // table header
    static final Color HOVER = new Color(0xEAF1EB);         // hover on light surfaces

    // ---- sidebar
    static final Color SIDEBAR = new Color(0x0F2A18);
    static final Color SIDEBAR_HOVER = new Color(0x1A3A25);
    static final Color SIDEBAR_ACTIVE = new Color(0x22492F);
    static final Color SIDEBAR_TEXT = new Color(0xC9D8CD);

    // ---- status colours
    static final Color RED = new Color(0xC62828);
    static final Color RED_DARK = new Color(0x9B1C1C);
    static final Color DEEP_GREEN = new Color(0x1D4D2B);    // dashboard "Active loans" card

    static final String APP_VERSION = "Version 1.0";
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
        UIManager.put("nimbusBlueGrey", new Color(0xA9BBAE));
        UIManager.put("control", BG);
        UIManager.put("nimbusLightBackground", Color.WHITE);
        UIManager.put("text", INK);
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
