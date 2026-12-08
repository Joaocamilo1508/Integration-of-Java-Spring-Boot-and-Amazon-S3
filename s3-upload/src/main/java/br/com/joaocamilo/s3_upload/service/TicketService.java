package br.com.joaocamilo.s3_upload.service;

import br.com.joaocamilo.s3_upload.api.request.TicketDataRequest;
import br.com.joaocamilo.s3_upload.api.response.FileUploadResponse;
import br.com.joaocamilo.s3_upload.client.TicketClient;
import br.com.joaocamilo.s3_upload.mapper.TicketMapper;
import org.springframework.stereotype.Service;

@Service
public class TicketService {

    private final FileUploadService service;
    private final TicketClient client;
    private final TicketMapper mapper;

    public TicketService(FileUploadService service, TicketClient client, TicketMapper mapper) {
        this.service = service;
        this.client = client;
        this.mapper = mapper;
    }

    public FileUploadResponse getTicket (TicketDataRequest request){

        var apirequest = client.getTicketBase64(request);

        var fileUploadRequest = mapper.ticketMapToFileUpload(apirequest);

        var apiresponse = service.upload(fileUploadRequest);

        return apiresponse;

    }
}
