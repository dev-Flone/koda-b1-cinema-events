package com.koda.kodamovie.storage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.tika.Tika;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.koda.kodamovie.config.FileStorageProperties;
import com.koda.kodamovie.exceptions.AttachmentException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FileValidationService {
    private final FileStorageProperties properties;
    private final Tika tika;

    public AllowedFileTypes validateRequest(MultipartFile file) {

        validateSize(file);

        String fileName = file.getOriginalFilename();
        validateFilename(fileName);

        String extension = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();

        AllowedFileTypes type = AllowedFileTypes.fromExtension(extension);
        validateDeclareContentType(file, type);

        return type;
    }

    public void validateContent(Path stagedFile, AllowedFileTypes expectedType) throws IOException {
        String detectedType;

        try (InputStream input = Files.newInputStream(stagedFile)) {
            detectedType = tika.detect(input);
        }

        boolean docxContainer = expectedType == AllowedFileTypes.DOCX
                && Set.of("application/zip", "application/x-tika-ooxml").contains(detectedType);

        if (!expectedType.contentType().equals(detectedType) && !docxContainer)
            throw new AttachmentException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Detected file type does not match");

        switch (expectedType) {
            case JPEG, PNG -> validateImage(stagedFile, expectedType);
            // case PDF -> validatePdf(stagedFile);
            case DOCX -> validateDocx(stagedFile);
            default -> {
            }
        }
    }

    // Helper
    private void validateSize(MultipartFile file) {

        if (file == null || file.isEmpty())
            throw new AttachmentException(HttpStatus.BAD_REQUEST, "File must not empty");

        if (file.getSize() > properties.maxFileSizeBytes())
            throw new AttachmentException(HttpStatus.CONTENT_TOO_LARGE, "File exceeds the maximum allowed size");

    }

    private void validateFilename(String filename) {

        if (filename == null || filename.contains(".,") || filename.lastIndexOf(".") < 0 || filename.endsWith(".")
                || filename.endsWith(" "))
            throw new AttachmentException(HttpStatus.BAD_REQUEST, "Invalid Filename");

    }

    private void validateDeclareContentType(MultipartFile file, AllowedFileTypes type) {

        String declared = file.getContentType();

        if (declared == null || declared.equalsIgnoreCase("application/octet-stream"))
            return;

        if (!type.contentType().equalsIgnoreCase(declared))
            throw new AttachmentException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Declared content-type doesn't match.");

    }

    private void validateImage(Path file, AllowedFileTypes expectedType) {

        try (ImageInputStream input = ImageIO.createImageInputStream(file.toFile())) {
            if (input == null)
                throw invalidStructure();

            var readers = ImageIO.getImageReaders(input);

            if (!readers.hasNext())
                throw invalidStructure();

            ImageReader reader = readers.next();

            try {

                reader.setInput(input, true, true);

                String format = reader.getFormatName().toLowerCase(Locale.ROOT);

                boolean matchingFormat = switch (expectedType) {
                    case JPEG -> format.equals("jpeg") || format.equals("jpg");
                    case PNG -> format.equals("png");
                    default -> false;
                };

                if (!matchingFormat)
                    throw invalidStructure();

                int width = reader.getWidth(0);
                int height = reader.getHeight(0);

                // long pixel = width * height;

                if (width <= 0 || height <= 0)
                    throw new AttachmentException(HttpStatus.BAD_REQUEST, "Image dimensions exceed the allowed limit");

                var image = reader.read(0);
                image.flush();

            } finally {

                reader.dispose();

            }
        } catch (IOException ex) {

            throw invalidStructure();

        }

    }

    private AttachmentException invalidStructure() {
        return new AttachmentException((HttpStatus.BAD_REQUEST), "Invalid or Unreadable file structure");
    }

    private void validateDocx(Path file) {

        try (

                InputStream input = Files.newInputStream(file);
                XWPFDocument document = new XWPFDocument(input)) {

            String mainContentType = document.getPackagePart().getContentType();
            String expectedMainType = "application/vnd.openxmlformats-" + "officedocument.wordprocessingml"
                    + ".document.main+xml";

            if (!expectedMainType.equals(mainContentType))
                throw invalidStructure();

        } catch (AttachmentException ex) {

            throw ex;

        } catch (IOException | RuntimeException ex) {

            throw invalidStructure();

        }

    }
}
