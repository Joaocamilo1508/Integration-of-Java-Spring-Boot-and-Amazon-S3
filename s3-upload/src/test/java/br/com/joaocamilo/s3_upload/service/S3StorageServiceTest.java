package br.com.joaocamilo.s3_upload.service;




import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

import java.net.URL;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class S3StorageServiceTest {

    private S3Client s3Client;
    private S3Presigner s3Presigner;
    private S3StorageService storageService;

    private static final String BUCKET_NAME = "spring-java-file-storage";

    @BeforeEach
    void setUp() {
        s3Client = mock(S3Client.class);
        s3Presigner = mock(S3Presigner.class);

        storageService = new S3StorageService(s3Client, s3Presigner);

        org.springframework.test.util.ReflectionTestUtils.setField(
                storageService,
                "bucketName",
                BUCKET_NAME
        );
    }

    @Test
    void shouldUploadFileToS3() {

        String fileName = "ticket.pdf";
        byte[] fileBytes = "PDF content".getBytes();
        String contentType = "application/pdf";

        storageService.uploadFile(fileName, fileBytes, contentType);

        verify(s3Client).putObject(
                argThat((PutObjectRequest request) ->
                        request.bucket().equals(BUCKET_NAME)
                                && request.key().equals(fileName)
                                && request.contentType().equals(contentType)
                ),
                any(RequestBody.class)
        );
    }

    @Test
    void shouldGenerateDownloadUrl() throws Exception {

        String objectKey = "ticket.pdf";
        String expectedUrl = "https://example.com/ticket.pdf";

        PresignedGetObjectRequest presignedRequest =
                mock(PresignedGetObjectRequest.class);

        when(s3Presigner.presignGetObject(
                any(GetObjectPresignRequest.class)
        )).thenReturn(presignedRequest);

        when(presignedRequest.url())
                .thenReturn(new URL(expectedUrl));

        String result = storageService.generateDownloadUrl(objectKey);

        assertThat(result).isEqualTo(expectedUrl);

        verify(s3Presigner).presignGetObject(
                argThat((GetObjectPresignRequest request) ->
                        request.signatureDuration()
                                .toMinutes() == 15
                                && request.getObjectRequest().bucket()
                                .equals(BUCKET_NAME)
                                && request.getObjectRequest().key()
                                .equals(objectKey)
                )
        );
    }
}

