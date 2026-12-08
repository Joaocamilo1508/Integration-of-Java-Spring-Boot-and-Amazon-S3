
package br.com.joaocamilo.s3_upload.api;

import br.com.joaocamilo.s3_upload.api.request.TicketDataRequest;
import br.com.joaocamilo.s3_upload.api.response.FileUploadResponse;
import br.com.joaocamilo.s3_upload.service.TicketService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TicketUploadApi.class)
class TicketUploadApiTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TicketService service;

    @Test
    void shouldGenerateTicketAndReturnUploadResponse() throws Exception {

        FileUploadResponse response = new FileUploadResponse(
                "ticket.pdf",
                "uuid-ticket.pdf",
                "https://example.com/ticket.pdf",
                15
        );

        when(service.getTicket(any(TicketDataRequest.class)))
                .thenReturn(response);

        String requestJson = """
                {
                  "bank": "banco_brasil",
                  "template": "moderno",
                  "data": {
                    "agencia": "3073",
                    "conta_corrente": "12345678",
                    "convenio": "1234567",
                    "carteira": "18",
                    "nosso_numero": "1042",
                    "numero_documento": "NF-2027-0042",
                    "valor": 1279.50,
                    "data_vencimento": "2027-09-10",
                    "cedente": "Empresa Exemplo LTDA",
                    "documento_cedente": "11222333000181",
                    "sacado": "Maria Aparecida",
                    "sacado_documento": "52998224725",
                    "sacado_endereco": "Rua Presidente Kennedy, 126A",
                    "instrucoes": ["Multa de 2% após vencimento"],
                    "chave_pix": "11222333000181",
                    "logo_empresa": "EXEMPLO",
                    "cor_marca": "1B4F8A",
                    "rodape_contato": "financeiro@exemplo.com.br"
                  }
                }
                """;

        mockMvc.perform(post("/api/files/upload")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.fileName").value("ticket.pdf"))
                .andExpect(jsonPath("$.objectKey").value("uuid-ticket.pdf"))
                .andExpect(jsonPath("$.url").value("https://example.com/ticket.pdf"))
                .andExpect(jsonPath("$.expiresInMinutes").value(15));

        verify(service, times(1)).getTicket(any(TicketDataRequest.class));
    }

    @Test
    void shouldReturnBadRequestWhenRequestBodyIsInvalid() throws Exception {
        mockMvc.perform(post("/api/files/upload")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ invalid json }"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }
}
