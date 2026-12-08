package br.com.joaocamilo.s3_upload.api.request;

import jakarta.validation.constraints.NotBlank;

public record FileUploadRequest(
        @NotBlank
        String fileName,

        @NotBlank
        String contentType,

        @NotBlank
        String base64
) {
}
