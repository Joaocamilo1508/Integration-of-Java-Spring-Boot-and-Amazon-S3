package br.com.joaocamilo.s3_upload.client.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties
public record GetTicketClientResponse(
        @JsonProperty("nosso_numero")
        String nossoNumero,

        @JsonProperty("codigo_barras")
        String codigoBarras,

        @JsonProperty("pdf_base64")
        String contentBase64
) {
}
