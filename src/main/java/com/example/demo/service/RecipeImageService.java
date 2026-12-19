package com.example.demo.service;

import com.example.demo.model.RecipeImage;
import com.example.demo.repository.RecipeImageRepository;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.Optional;

@Service
public class RecipeImageService {

    private final RecipeImageRepository imageRepository;

    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;

    public RecipeImageService(
            RecipeImageRepository imageRepository
    ) {
        this.imageRepository = imageRepository;
    }

    // Сохранение фотографии
    public void saveImage(
            int recipeId, MultipartFile image
    ) {
        // Если фотография не выбрана, оставляем предыдущую
        if (image == null || image.isEmpty()) {
            return;
        }
        // Проверка размера
        if (image.getSize() > MAX_FILE_SIZE) {
            throw new InvalidRecipeException("Image size must not exceed 5 MB.");
        }
        try (var input = image.getInputStream();
             ImageInputStream imageStream = ImageIO.createImageInputStream(input)) {
            if (imageStream == null) {
                throw new InvalidRecipeException("Invalid image file.");
            }

            Iterator<ImageReader> readers = ImageIO.getImageReaders(imageStream);
            if (!readers.hasNext()) {
                throw new InvalidRecipeException("Please upload a JPG or PNG image.");
            }

            ImageReader reader = readers.next();
            try {
                reader.setInput(imageStream);
                String format = reader.getFormatName();
                boolean isJpeg = format.equalsIgnoreCase("JPEG");
                boolean isPng = format.equalsIgnoreCase("PNG");

                // Проверка формата
                if (!isJpeg && !isPng) {
                    throw new InvalidRecipeException("Only JPG and PNG images are allowed.");
                }
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);

                // Проверка разрешения фотографии
                if (width > 6000 || height > 6000 || (long) width * height > 16000000) {
                    throw new InvalidRecipeException("Image resolution is too large.");
                }

                BufferedImage bufferedImage = reader.read(0);
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                String outputFormat = isJpeg ? "jpg" : "png";
                String contentType = isJpeg ? "image/jpeg" : "image/png";

                if (!ImageIO.write(bufferedImage, outputFormat, output)) {
                    throw new InvalidRecipeException("Cannot process this image.");
                }
                RecipeImage recipeImage = new RecipeImage(output.toByteArray(), contentType);
                imageRepository.save(recipeId, recipeImage);
            } finally {
                reader.dispose();
            }
        } catch (IOException exception) {
            throw new InvalidRecipeException("Unable to upload the image."
            );
        }
    }

    // Получение фотографии
    public Optional<RecipeImage> getImage(int recipeId) {
        return imageRepository.findByRecipeId(recipeId);
    }
}