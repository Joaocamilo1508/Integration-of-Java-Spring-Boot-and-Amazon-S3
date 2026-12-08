package br.com.joaocamilo.s3_upload.mapper;

import br.com.joaocamilo.s3_upload.api.request.FileUploadRequest;
import br.com.joaocamilo.s3_upload.client.response.GetTicketClientResponse;
import org.springframework.stereotype.Component;

@Component
public class TicketMapper {

    private static final String TICKET = "ticket.pdf";
    private static final String CONTENT_TYPE = "application/pdf";

    public FileUploadRequest ticketMapToFileUpload (GetTicketClientResponse response){
        return new FileUploadRequest(
                TICKET,
                CONTENT_TYPE,
                response.contentBase64()
        );

    }
}
