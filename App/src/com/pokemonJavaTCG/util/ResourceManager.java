package com.pokemonJavaTCG.util;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

public final class ResourceManager {

    private ResourceManager() {
    }

    public static URL findResource(String path) {
        if (!ValidationUtil.hasText(path)) {
            return null;
        }
        URL url = ResourceManager.class.getResource(path);
        if (url != null) {
            return url;
        }
        // Fallback for when resources/ is not on the classpath (IDE or plain javac/java runs).
        String relative = path;
        if (path.startsWith("/")) {
            relative = path.substring(1);
        }
        for (String root : new String[] {"App/resources", "resources", "../resources"}) {
            Path file = Paths.get(root, relative);
            if (Files.isRegularFile(file)) {
                try {
                    return file.toUri().toURL();
                } catch (MalformedURLException exception) {
                    return null;
                }
            }
        }
        return null;
    }

    public static ImageIcon loadIcon(String path, int maxWidth, int maxHeight) {
        if (!ValidationUtil.hasText(path)) {
            return null;
        }
        if (maxWidth <= 0 || maxHeight <= 0) {
            System.err.println("Invalid icon dimensions for: " + path);
            return null;
        }
        URL resourceUrl = findResource(path);
        if (resourceUrl == null) {
            System.err.println("Icon resource not found: " + path);
            return null;
        }
        ImageIcon originalIcon = new ImageIcon(resourceUrl);
        int originalWidth = originalIcon.getIconWidth();
        int originalHeight = originalIcon.getIconHeight();
        if (originalWidth <= 0 || originalHeight <= 0) {
            System.err.println("Unable to read icon: " + path);
            return null;
        }
        double scale = Math.min((double) maxWidth / originalWidth, (double) maxHeight / originalHeight);
        int scaledWidth = Math.max(1, (int) (originalWidth * scale));
        int scaledHeight = Math.max(1, (int) (originalHeight * scale));
        Image scaledImage = originalIcon.getImage().getScaledInstance(scaledWidth, scaledHeight, Image.SCALE_SMOOTH);
        return new ImageIcon(scaledImage);
    }

    public static ImageIcon loadStretchedIcon(String path, int width, int height) {
        if (width <= 0 || height <= 0) {
            System.err.println("Invalid icon dimensions for: " + path);
            return null;
        }
        URL resource = findResource(path);
        if (resource == null) {
            System.err.println("Icon resource not found: " + path);
            return null;
        }
        ImageIcon original = new ImageIcon(resource);
        if (original.getIconWidth() <= 0 || original.getIconHeight() <= 0) {
            System.err.println("Unable to read icon: " + path);
            return null;
        }
        Image scaled = original.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    public static ImageIcon loadSprite(String path, int maxWidth, int maxHeight) {
        if (!ValidationUtil.hasText(path)) {
            return null;
        }
        if (maxWidth <= 0 || maxHeight <= 0) {
            System.err.println("Invalid sprite dimensions for: " + path);
            return null;
        }
        URL resourceUrl = findResource(path);
        if (resourceUrl == null) {
            System.err.println("Sprite resource not found: " + path);
            return null;
        }

        BufferedImage originalImage;
        try {
            originalImage = ImageIO.read(resourceUrl);
        } catch (IOException exception) {
            System.err.println("Unable to read sprite " + path + ": " + exception.getMessage());
            return null;
        }
        if (originalImage == null) {
            System.err.println("Unable to read sprite: " + path);
            return null;
        }

        int minX = originalImage.getWidth();
        int minY = originalImage.getHeight();
        int maxX = -1;
        int maxY = -1;

        for (int y = 0; y < originalImage.getHeight(); y++) {
            for (int x = 0; x < originalImage.getWidth(); x++) {
                int alpha = (originalImage.getRGB(x, y) >>> 24) & 0xFF;
                if (alpha > 0) {
                    if (x < minX) minX = x;
                    if (y < minY) minY = y;
                    if (x > maxX) maxX = x;
                    if (y > maxY) maxY = y;
                }
            }
        }

        if (maxX < minX || maxY < minY) {
            System.err.println("Sprite is transparent: " + path);
            return null;
        }

        BufferedImage cropped = originalImage.getSubimage(minX, minY, maxX - minX + 1, maxY - minY + 1);
        double scale = Math.min((double) maxWidth / cropped.getWidth(), (double) maxHeight / cropped.getHeight());
        int scaledWidth = Math.max(1, (int) Math.round(cropped.getWidth() * scale));
        int scaledHeight = Math.max(1, (int) Math.round(cropped.getHeight() * scale));

        BufferedImage scaledImage = new BufferedImage(scaledWidth, scaledHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = scaledImage.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            graphics.drawImage(cropped, 0, 0, scaledWidth, scaledHeight, null);
        } finally {
            graphics.dispose();
        }
        return new ImageIcon(scaledImage);
    }

}