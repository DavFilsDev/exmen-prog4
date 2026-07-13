package com.example.demo.service;

import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import lombok.SneakyThrows;
import org.springframework.stereotype.Component;

@Component
public class ImageGrayscaleConverter {

    @SneakyThrows
    public File toGrayscale(File source, File destination, String formatName) {
        BufferedImage original = ImageIO.read(source);
        BufferedImage grayscale =
                new BufferedImage(original.getWidth(), original.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
        grayscale.getGraphics().drawImage(original, 0, 0, null);
        ImageIO.write(grayscale, formatName, destination);
        return destination;
    }
}