package com.koda.kodamovie.storage;

import java.util.Arrays;
import java.util.Set;

import org.springframework.http.HttpStatus;

import com.koda.kodamovie.exceptions.AttachmentException;

public enum AllowedFileTypes {

    JPEG(
            Set.of("jpg", "jpeg"), "image/jpeg"),

    PNG(
            Set.of("png"), "image/png"),

    DOCX(
            Set.of("docx", "doc"), "application/vnd.openxmlformats-officedocument" + ".wordprocessingml.document");

    private final Set<String> extensions;
    private final String contentType;

    AllowedFileTypes(Set<String> extensions, String contentType) {
        this.extensions = extensions;
        this.contentType = contentType;
    }

    public String contentType() {
        return contentType;
    }

    public static AllowedFileTypes fromExtension(String extension) {
        return Arrays.stream(values()).filter(type -> type.extensions.contains(extension)).findFirst().orElseThrow(
                () -> new AttachmentException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "File extension is not allowed"));

    }
}
