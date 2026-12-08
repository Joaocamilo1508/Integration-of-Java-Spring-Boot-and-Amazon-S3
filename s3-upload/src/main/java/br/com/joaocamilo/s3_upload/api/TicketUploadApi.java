package br.com.joaocamilo.s3_upload.api;

import br.com.joaocamilo.s3_upload.api.request.TicketDataRequest;
import br.com.joaocamilo.s3_upload.api.response.FileUploadResponse;
import br.com.joaocamilo.s3_upload.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Ticket Generation", description = "Operações de geração e armazenamento de boletos")
@RestController
@RequestMapping("/api/files")
public class TicketUploadApi {
    private final TicketService service;

    public TicketUploadApi( TicketService service) {
        this.service = service;
    }

    @Operation(
            summary = "Gerar boleto e armazenar no S3",
            description = "Gera boleto em Base64 e realiza o upload para o Amazon S3"
    )
    @PostMapping("/upload")
    public ResponseEntity<FileUploadResponse> upload(
            @Valid @RequestBody TicketDataRequest request
    ) {

        FileUploadResponse response = service.getTicket(request);

        return ResponseEntity.ok(response);
    }
}
