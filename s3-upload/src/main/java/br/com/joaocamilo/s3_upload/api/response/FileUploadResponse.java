package br.com.joaocamilo.s3_upload.api.response;

public record FileUploadResponse(
        String fileName,
        String objectKey,
        String url,
        long expiresInMinutes
) {
}
