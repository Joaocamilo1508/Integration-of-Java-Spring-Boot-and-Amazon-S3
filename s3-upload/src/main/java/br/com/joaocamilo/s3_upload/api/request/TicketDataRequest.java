package br.com.joaocamilo.s3_upload.api.request;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record TicketDataRequest(
        String bank,
        String template,
        TicketData data

) {
    public record TicketData(
            String agencia,
            String conta_corrente,
            String convenio,
            String carteira,
            String nosso_numero,
            String numero_documento,
            BigDecimal valor,
            LocalDate data_vencimento,
            String cedente,
            String documento_cedente,
            String sacado,
            String sacado_documento,
            String sacado_endereco,
            List<String> instrucoes,
            String chave_pix,
            String logo_empresa,
            String cor_marca,
            String rodape_contato
    ){}
}
