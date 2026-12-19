package com.mycompany.FoodDeliveryDashboard.presentation;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * Colours, images and card components used by the customer-facing screens
 * (restaurants and menu browsing).
 */
final class CustomerUi {

    private static final Logger LOGGER = Logger.getLogger(CustomerUi.class.getName());

    static final Color HEADER = new Color(53, 18, 15);
    static final Color BACKGROUND = new Color(255, 240, 217);
    static final Color CARD = new Color(255, 252, 246);
    static final Color ACCENT = new Color(240, 90, 40);
    static final Color ACCENT_DARK = new Color(200, 62, 37);
    static final Color GOLD = new Color(230, 162, 60);
    static final Color TEXT = new Color(53, 18, 15);
    static final Color MUTED = new Color(130, 95, 75);
    static final Color GREEN = new Color(46, 150, 80);
    static final Color RED = new Color(200, 62, 37);

    static final int CARD_WIDTH = 220;
    static final int IMAGE_HEIGHT = 135;

    private static final Map<String, BufferedImage> SOURCE_CACHE = new HashMap<String, BufferedImage>();

    private CustomerUi() {
    }

    // ------------------------------------------------------------------ images

    private static synchronized BufferedImage load(String path) {
        BufferedImage cached = SOURCE_CACHE.get(path);
        if (cached != null) {
            return cached;
        }
        try (InputStream stream = CustomerUi.class.getResourceAsStream(path)) {
            if (stream == null) {
                LOGGER.warning("Image resource not found: " + path);
                return null;
            }
            BufferedImage image = ImageIO.read(stream);
            SOURCE_CACHE.put(path, image);
            return image;
        } catch (IOException ex) {
            LOGGER.log(Level.WARNING, "Could not read image " + path, ex);
            return null;
        }
    }

    /** Returns the classpath image scaled and cropped (cover) to the requested size. */
    static BufferedImage cover(String path, int width, int height) {
        BufferedImage target = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = target.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(BACKGROUND);
        g.fillRect(0, 0, width, height);

        BufferedImage source = load(path);
        if (source != null) {
            double scale = Math.max(width / (double) source.getWidth(),
                    height / (double) source.getHeight());
            int w = (int) Math.ceil(source.getWidth() * scale);
            int h = (int) Math.ceil(source.getHeight() * scale);
            g.drawImage(source, (width - w) / 2, (height - h) / 2, w, h, null);
        }
        g.dispose();
        return target;
    }

    /** Picks one of the generated storefront pictures for a restaurant name. */
    static String bannerFor(String restaurantName) {
        String key = restaurantName == null ? "" : restaurantName.trim().toLowerCase(Locale.ROOT);
        int index = (key.hashCode() & 0x7fffffff) % 6 + 1;
        return "/rest_banner_" + index + ".png";
    }

    /** Picks a food picture from the meal's name and type. */
    static String mealImageFor(String name, String type) {
        String text = ((name == null ? "" : name) + " " + (type == null ? "" : type))
                .toLowerCase(Locale.ROOT);

        if (containsAny(text, "burger", "برغر", "همبرغر", "hamburger")) return "/meal_burger.png";
        if (containsAny(text, "pizza", "بيتزا")) return "/meal_pizza.png";
        if (containsAny(text, "pasta", "spaghetti", "مكرونة", "باستا", "معكرونة")) return "/meal_pasta.png";
        if (containsAny(text, "fries", "potato", "بطاطا", "بطاطس")) return "/meal_fries.png";
        if (containsAny(text, "shawarma", "wrap", "sandwich", "kebab", "شاورما", "ساندويش", "سندويش", "كباب", "فلافل")) return "/meal_wrap.png";
        if (containsAny(text, "chicken", "broast", "دجاج", "فراخ", "بروستد", "جناح")) return "/meal_chicken.png";
        if (containsAny(text, "salad", "سلطة", "سلطه")) return "/meal_salad.png";
        if (containsAny(text, "drink", "juice", "cola", "pepsi", "coffee", "tea", "water", "عصير", "مشروب", "قهوة", "شاي", "بيبسي", "ماء")) return "/meal_drink.png";
        if (containsAny(text, "dessert", "cake", "ice", "sweet", "waffle", "كيك", "حلو", "آيس", "كنافة", "وافل", "بسبوسة")) return "/meal_dessert.png";
        return "/meal_generic.png";
    }

    private static boolean containsAny(String text, String... words) {
        for (String word : words) {
            if (text.contains(word)) {
                return true;
            }
        }
        return false;
    }

    /** City picture with the city name written on it. */
    static BufferedImage cityImage(String city, int width, int height) {
        BufferedImage image = cover("/city_banner.png", width, height);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(new Color(0, 0, 0, 90));
        g.fillRect(0, height - 54, width, 54);
        g.setColor(Color.WHITE);
        Font font = new Font("Segoe UI", Font.BOLD, 26);
        g.setFont(font);
        FontMetrics metrics = g.getFontMetrics();
        String text = city == null ? "" : city;
        g.drawString(text, Math.max(8, (width - metrics.stringWidth(text)) / 2), height - 18);
        g.dispose();
        return image;
    }

    /** Adds a small coloured pill (for example "Open") to the top-right corner of a picture. */
    static BufferedImage withBadge(BufferedImage image, String text, Color color) {
        if (text == null || text.isEmpty()) {
            return image;
        }
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(new Font("Segoe UI", Font.BOLD, 13));
        FontMetrics metrics = g.getFontMetrics();
        int w = metrics.stringWidth(text) + 20;
        int h = 24;
        int x = image.getWidth() - w - 8;
        int y = 8;
        g.setColor(color);
        g.fillRoundRect(x, y, w, h, h, h);
        g.setColor(Color.WHITE);
        g.drawString(text, x + 10, y + 17);
        g.dispose();
        return image;
    }

    // -------------------------------------------------------------- components

    static JButton button(String text) {
        JButton button = new JButton(text);
        button.setBackground(ACCENT);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    static JButton goldButton(String text) {
        JButton button = button(text);
        button.setBackground(GOLD);
        button.setForeground(Color.BLACK);
        return button;
    }

    static JLabel heading(String text, int size) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, size));
        label.setForeground(TEXT);
        return label;
    }

    static JLabel muted(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(MUTED);
        return label;
    }

    /** Builds a restaurant/city/meal card: picture on top, texts and buttons below. */
    static JPanel card(Image picture, String title, String subtitle, JComponent... actions) {

        JPanel card = new RoundedPanel();
        card.setLayout(new BorderLayout(0, 0));
        card.setPreferredSize(new Dimension(CARD_WIDTH, IMAGE_HEIGHT + 128 + (actions.length > 1 ? 36 : 0)));

        JLabel image = new JLabel(new ImageIcon(picture));
        image.setPreferredSize(new Dimension(CARD_WIDTH - 4, IMAGE_HEIGHT));
        card.add(image, BorderLayout.NORTH);

        JPanel texts = new JPanel();
        texts.setOpaque(false);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        texts.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));

        JLabel titleLabel = heading("<html>" + escape(title) + "</html>", 16);
        titleLabel.setAlignmentX(0f);
        texts.add(titleLabel);

        if (subtitle != null && !subtitle.isEmpty()) {
            JLabel sub = muted("<html>" + escape(subtitle) + "</html>");
            sub.setAlignmentX(0f);
            texts.add(sub);
        }
        card.add(texts, BorderLayout.CENTER);

        if (actions.length > 0) {
            JPanel south = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
            south.setOpaque(false);
            for (JComponent action : actions) {
                south.add(action);
            }
            card.add(south, BorderLayout.SOUTH);
        }

        return card;
    }

    static String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    static JScrollPane scroll(JComponent view) {
        JScrollPane pane = new JScrollPane(view);
        pane.setBorder(BorderFactory.createEmptyBorder());
        pane.getViewport().setBackground(BACKGROUND);
        pane.getVerticalScrollBar().setUnitIncrement(24);
        pane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        return pane;
    }

    /** White rounded card with a soft border. */
    static class RoundedPanel extends JPanel {

        RoundedPanel() {
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(CARD);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g.setColor(new Color(53, 18, 15, 90));
            g.setStroke(new BasicStroke(2f));
            g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 18, 18);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    /** Panel that lays its children out in rows and wraps to the scroll pane width. */
    static class WrapPanel extends JPanel implements Scrollable {

        WrapPanel() {
            super(new WrapLayout(FlowLayout.LEFT, 14, 14));
            setBackground(BACKGROUND);
            setBorder(BorderFactory.createEmptyBorder(6, 10, 10, 10));
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle visibleRect, int orientation, int direction) {
            return 24;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle visibleRect, int orientation, int direction) {
            return Math.max(24, visibleRect.height - 40);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    /** FlowLayout that reports a taller preferred size when the content wraps. */
    static class WrapLayout extends FlowLayout {

        WrapLayout(int align, int hgap, int vgap) {
            super(align, hgap, vgap);
        }

        @Override
        public Dimension preferredLayoutSize(Container target) {
            return layoutSize(target, true);
        }

        @Override
        public Dimension minimumLayoutSize(Container target) {
            Dimension minimum = layoutSize(target, false);
            minimum.width -= getHgap() + 1;
            return minimum;
        }

        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                Container container = target;
                while (container.getSize().width == 0 && container.getParent() != null) {
                    container = container.getParent();
                }
                int targetWidth = container.getSize().width;
                if (targetWidth == 0) {
                    targetWidth = Integer.MAX_VALUE;
                }

                int hgap = getHgap();
                int vgap = getVgap();
                Insets insets = target.getInsets();
                int horizontal = insets.left + insets.right + hgap * 2;
                int maxWidth = targetWidth - horizontal;

                Dimension dim = new Dimension(0, 0);
                int rowWidth = 0;
                int rowHeight = 0;

                for (int i = 0; i < target.getComponentCount(); i++) {
                    java.awt.Component component = target.getComponent(i);
                    if (!component.isVisible()) {
                        continue;
                    }
                    Dimension d = preferred ? component.getPreferredSize() : component.getMinimumSize();
                    if (rowWidth + d.width > maxWidth) {
                        addRow(dim, rowWidth, rowHeight);
                        rowWidth = 0;
                        rowHeight = 0;
                    }
                    if (rowWidth != 0) {
                        rowWidth += hgap;
                    }
                    rowWidth += d.width;
                    rowHeight = Math.max(rowHeight, d.height);
                }
                addRow(dim, rowWidth, rowHeight);

                dim.width += horizontal;
                dim.height += insets.top + insets.bottom + vgap * 2;

                Container scrollPane = SwingUtilities.getAncestorOfClass(JScrollPane.class, target);
                if (scrollPane != null && target.isValid()) {
                    dim.width -= hgap + 1;
                }
                return dim;
            }
        }

        private void addRow(Dimension dim, int rowWidth, int rowHeight) {
            dim.width = Math.max(dim.width, rowWidth);
            if (dim.height > 0) {
                dim.height += getVgap();
            }
            dim.height += rowHeight;
        }
    }

    /** Small helper for centred, wrapped information text. */
    static JLabel centered(String html) {
        JLabel label = new JLabel(html, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        label.setForeground(MUTED);
        return label;
    }
}
