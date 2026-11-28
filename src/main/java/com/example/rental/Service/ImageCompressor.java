package com.example.rental.service;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;

// Shrinks a photo so its longest side is at most MAX_SIDE, and re-encodes it as JPEG.
// Re-encoding also removes camera and location metadata. Images this server cannot decode
// (such as WebP) are kept as uploaded.
public final class ImageCompressor {

    static final int MAX_SIDE = 1600;
    static final float QUALITY = 0.82f;

    public record Result(byte[] bytes, String extension) {}

    private ImageCompressor() {}

    public static Result compress(byte[] original, String extension) {
        try {
            BufferedImage source = ImageIO.read(new ByteArrayInputStream(original));
            if (source == null) {
                return new Result(original, extension);
            }
            int[] size = targetSize(source.getWidth(), source.getHeight(), MAX_SIDE);

            // White background, so transparent PNGs don't turn black when saved as JPEG.
            BufferedImage out = new BufferedImage(size[0], size[1], BufferedImage.TYPE_INT_RGB);
            Graphics2D g = out.createGraphics();
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, size[0], size[1]);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(source, 0, 0, size[0], size[1], null);
            g.dispose();

            return new Result(writeJpeg(out), "jpg");
        } catch (Exception e) {
            return new Result(original, extension);
        }
    }

    /** New width and height that keep the aspect ratio, with the longest side at most maxSide. */
    public static int[] targetSize(int width, int height, int maxSide) {
        if (width <= 0 || height <= 0) {
            return new int[] {width, height};
        }
        int largest = Math.max(width, height);
        if (largest <= maxSide) {
            return new int[] {width, height};
        }
        double scale = (double) maxSide / largest;
        return new int[] {
                Math.max(1, (int) Math.round(width * scale)),
                Math.max(1, (int) Math.round(height * scale))
        };
    }

    private static byte[] writeJpeg(BufferedImage image) throws IOException {
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
        if (!writers.hasNext()) {
            throw new IOException("No JPEG writer is available on this server");
        }
        ImageWriter writer = writers.next();
        try {
            ImageWriteParam param = writer.getDefaultWriteParam();
            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            param.setCompressionQuality(QUALITY);

            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (ImageOutputStream out = ImageIO.createImageOutputStream(bytes)) {
                writer.setOutput(out);
                writer.write(null, new IIOImage(image, null, null), param);
            }
            return bytes.toByteArray();
        } finally {
            writer.dispose();
        }
    }
}
