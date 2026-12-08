package br.com.joaocamilo.s3_upload.client;

import br.com.joaocamilo.s3_upload.client.response.GetTicketClientResponse;
import br.com.joaocamilo.s3_upload.api.request.TicketDataRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class TicketClient {

    private final WebClient webClient;

    public TicketClient(
           WebClient webClient
    ) {
        this.webClient = webClient;
    }

    public GetTicketClientResponse getTicketBase64(TicketDataRequest request){

        return webClient.post()
                .uri("/api/render/boleto")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(GetTicketClientResponse.class)
                .block();

    }
}
