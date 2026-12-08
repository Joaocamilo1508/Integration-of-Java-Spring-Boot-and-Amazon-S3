package br.com.joaocamilo.s3_upload.service;




import br.com.joaocamilo.s3_upload.api.request.TicketDataRequest;
import br.com.joaocamilo.s3_upload.api.response.FileUploadResponse;
import br.com.joaocamilo.s3_upload.client.TicketClient;
import br.com.joaocamilo.s3_upload.client.response.GetTicketClientResponse;
import br.com.joaocamilo.s3_upload.mapper.TicketMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class TicketServiceTest {

    private FileUploadService fileUploadService;
    private TicketClient ticketClient;
    private TicketMapper ticketMapper;

    private TicketService ticketService;

    @BeforeEach
    void setUp() {
        fileUploadService = mock(FileUploadService.class);
        ticketClient = mock(TicketClient.class);
        ticketMapper = mock(TicketMapper.class);

        ticketService = new TicketService(
                fileUploadService,
                ticketClient,
                ticketMapper
        );
    }

    @Test
    void shouldGenerateTicketAndUploadFileToS3() {

        TicketDataRequest request = mock(TicketDataRequest.class);

        GetTicketClientResponse apiRequest =
                new GetTicketClientResponse(
                        "1042",
                        "00190500954014481606906809350314337370000000100",
                        "JVBERi0xLjQK"
                );
        var fileUploadRequest =
                mock(br.com.joaocamilo.s3_upload.api.request.FileUploadRequest.class);

        FileUploadResponse expectedResponse =
                new FileUploadResponse(
                        "ticket.pdf",
                        "uuid-ticket.pdf",
                        "https://example.com/ticket.pdf",
                        15
                );

        when(ticketClient.getTicketBase64(request))
                .thenReturn(apiRequest);

        when(ticketMapper.ticketMapToFileUpload(apiRequest))
                .thenReturn(fileUploadRequest);

        when(fileUploadService.upload(fileUploadRequest))
                .thenReturn(expectedResponse);

        FileUploadResponse response = ticketService.getTicket(request);

        assertThat(response).isNotNull();
        assertThat(response).isEqualTo(expectedResponse);

        verify(ticketClient).getTicketBase64(request);
        verify(ticketMapper).ticketMapToFileUpload(apiRequest);
        verify(fileUploadService).upload(fileUploadRequest);
    }
}
