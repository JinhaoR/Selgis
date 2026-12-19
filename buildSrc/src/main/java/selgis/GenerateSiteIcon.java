package selgis;

import org.gradle.api.DefaultTask;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.*;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.util.Locale;

public abstract class GenerateSiteIcon extends DefaultTask {
    @Input public abstract Property<String> getAppName();
    @Input public abstract Property<String> getHost();
    @Input public abstract Property<Boolean> getFetchFavicon();
    @Optional @InputFile @PathSensitive(PathSensitivity.NONE)
    public abstract RegularFileProperty getLocalIcon();
    @OutputDirectory public abstract DirectoryProperty getResDir();

    @TaskAction
    public void generate() throws IOException {
        BufferedImage logo = null;
        if (getLocalIcon().isPresent()) {
            logo = ImageIO.read(getLocalIcon().get().getAsFile());
            if (logo == null) throw new IOException("selgis.properties: choose a PNG or JPEG icon");
        } else if (getFetchFavicon().get()) {
            try {
                logo = favicon(getHost().get());
            } catch (IOException ex) {
                getLogger().warn("Favicon lookup failed ({}). Using the app initial.", ex.getMessage());
            }
        }

        // At xxxhdpi, a 46dp square stays inside the adaptive icon's 66dp safe circle.
        var res = getResDir().get().getAsFile();
        write(new File(res, "drawable-xxxhdpi/site_logo.png"), logo, 432, 184);
        write(new File(res, "mipmap-xxxhdpi/ic_launcher.png"), logo, 192, 128);
    }

    private static BufferedImage favicon(String host) throws IOException {
        // This lookup is opt-in. Never send the launch path, query or fragment.
        var url = URI.create("https://www.google.com/s2/favicons?sz=256&domain=" + host);
        var connection = url.toURL().openConnection();
        connection.setConnectTimeout(10_000);
        connection.setReadTimeout(15_000);
        try (var stream = connection.getInputStream()) {
            byte[] data = stream.readNBytes(1024 * 1024 + 1);
            if (data.length > 1024 * 1024) throw new IOException("icon exceeds 1 MiB");
            var image = ImageIO.read(new ByteArrayInputStream(data));
            if (image == null) throw new IOException("no usable icon");
            return image;
        }
    }

    private void write(File file, BufferedImage logo, int size, int box) throws IOException {
        var image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (size == 192) {
                // Older launchers have no adaptive icon background.
                g.setColor(Color.WHITE);
                g.fillRoundRect(0, 0, size, size, 48, 48);
            }
            if (logo == null) {
                String name = getAppName().get();
                String initial = name.substring(0, name.offsetByCodePoints(0, 1)).toUpperCase(Locale.ROOT);
                var font = new Font(Font.SANS_SERIF, Font.BOLD, box);
                var shape = font.createGlyphVector(g.getFontRenderContext(), initial).getOutline();
                var bounds = shape.getBounds2D();
                double scale = box / Math.max(1, Math.max(bounds.getWidth(), bounds.getHeight()));
                g.translate(size / 2.0, size / 2.0);
                g.scale(scale, scale);
                g.translate(-bounds.getCenterX(), -bounds.getCenterY());
                g.setColor(Color.getHSBColor(Math.floorMod(getHost().get().hashCode(), 360) / 360f, 0.75f, 0.60f));
                g.fill(shape);
            } else {
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                double scale = (double) box / Math.max(logo.getWidth(), logo.getHeight());
                int w = Math.max(1, (int) Math.round(logo.getWidth() * scale));
                int h = Math.max(1, (int) Math.round(logo.getHeight() * scale));
                g.drawImage(logo, (size - w) / 2, (size - h) / 2, w, h, null);
            }
        } finally {
            g.dispose();
        }
        Files.createDirectories(file.toPath().getParent());
        ImageIO.write(image, "png", file);
    }
}
