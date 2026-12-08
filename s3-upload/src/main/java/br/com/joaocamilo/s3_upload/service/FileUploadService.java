package br.com.joaocamilo.s3_upload.service;

import br.com.joaocamilo.s3_upload.api.request.FileUploadRequest;
import br.com.joaocamilo.s3_upload.api.response.FileUploadResponse;
import org.springframework.stereotype.Service;

import java.util.Base64;
import java.util.UUID;

@Service
public class FileUploadService {

    private final S3StorageService s3StorageService;

    public FileUploadService(S3StorageService s3StorageService) {
        this.s3StorageService = s3StorageService;
    }

    public FileUploadResponse upload(FileUploadRequest request) {

        byte[] fileBytes = Base64.getDecoder()
                .decode(request.base64());

        String objectKey = UUID.randomUUID()
                + "-" + request.fileName();

        s3StorageService.uploadFile(
                objectKey,
                fileBytes,
                request.contentType()
        );

        String url = s3StorageService.generateDownloadUrl(objectKey);

        return new FileUploadResponse(
                request.fileName(),
                objectKey,
                url,
                15
        );
    }
}
