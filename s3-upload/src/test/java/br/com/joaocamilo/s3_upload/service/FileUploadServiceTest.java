package br.com.joaocamilo.s3_upload.service;

import br.com.joaocamilo.s3_upload.api.request.FileUploadRequest;
import br.com.joaocamilo.s3_upload.api.response.FileUploadResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class FileUploadServiceTest {

    private S3StorageService s3StorageService;
    private FileUploadService fileUploadService;

    @BeforeEach
    void setUp() {
        s3StorageService = mock(S3StorageService.class);
        fileUploadService = new FileUploadService(s3StorageService);
    }

    @Test
    void shouldUploadFileAndReturnResponse() {

        String fileName = "ticket.pdf";
        String contentType = "application/pdf";
        String content = "PDF content";

        String base64 = Base64.getEncoder()
                .encodeToString(content.getBytes(StandardCharsets.UTF_8));

        FileUploadRequest request = new FileUploadRequest(
                fileName,
                contentType,
                base64
        );

        when(s3StorageService.generateDownloadUrl(anyString()))
                .thenReturn("https://example.com/ticket.pdf");

        FileUploadResponse response = fileUploadService.upload(request);

        ArgumentCaptor<String> objectKeyCaptor =
                ArgumentCaptor.forClass(String.class);

        ArgumentCaptor<byte[]> fileBytesCaptor =
                ArgumentCaptor.forClass(byte[].class);

        ArgumentCaptor<String> contentTypeCaptor =
                ArgumentCaptor.forClass(String.class);

        verify(s3StorageService).uploadFile(
                objectKeyCaptor.capture(),
                fileBytesCaptor.capture(),
                contentTypeCaptor.capture()
        );

        assertThat(response).isNotNull();
        assertThat(response.fileName()).isEqualTo(fileName);
        assertThat(response.objectKey()).isEqualTo(objectKeyCaptor.getValue());
        assertThat(response.url()).isEqualTo("https://example.com/ticket.pdf");
        assertThat(response.expiresInMinutes()).isEqualTo(15);

        assertThat(objectKeyCaptor.getValue())
                .endsWith("-" + fileName);

        assertThat(fileBytesCaptor.getValue())
                .isEqualTo(content.getBytes(StandardCharsets.UTF_8));

        assertThat(contentTypeCaptor.getValue())
                .isEqualTo(contentType);

        verify(s3StorageService).generateDownloadUrl(
                objectKeyCaptor.getValue()
        );
    }
}

