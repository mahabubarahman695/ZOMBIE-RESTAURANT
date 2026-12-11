package gui;

import javax.swing.ImageIcon;
import java.awt.Image;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;


public class IconLoader {
    private static final Map<String, ImageIcon> CACHE = new HashMap<>();

    private IconLoader() {
    }

    public static ImageIcon load(String name, int size) {
        String fileName = name.toLowerCase().replace(' ', '_');
        String key = fileName + "@" + size;

        if (CACHE.containsKey(key)) {
            return CACHE.get(key);
        }

        ImageIcon icon = null;
        URL url = IconLoader.class.getResource("/images/" + fileName + ".png");
        if (url != null) {
            Image scaled = new ImageIcon(url).getImage()
                    .getScaledInstance(size, size, Image.SCALE_SMOOTH);
            icon = new ImageIcon(scaled);
        }

        CACHE.put(key, icon);  
        return icon;
    }

    /** Loads a picture at its normal size (used for the opening image). Returns null if it is missing. */
    public static Image loadImage(String name) {
        URL url = IconLoader.class.getResource("/images/" + name + ".png");
        return url == null ? null : new ImageIcon(url).getImage();
    }
}
