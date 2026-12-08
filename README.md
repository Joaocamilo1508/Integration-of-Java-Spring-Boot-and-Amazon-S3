# ****Integração Java Spring Boot 🍃 e Amazon S3 ☁️**** 

Backend desenvolvido com Java 21 e Spring Boot para integrar uma API externa de geração de boletos
e o Amazon S3. O fluxo recebe os dados do boleto, chama uma API FastAPI executada em Docker,
recebe o PDF codificado em Base64, decodifica o conteúdo, armazena o arquivo no S3 e devolve uma
URL pré-assinada com validade de 15 minutos.

#
```bash
***Atenção:*** a API externa é utilizada para geração de documentos em modo offline. A geração de um PDF
não significa que o boleto foi registrado em uma instituição financeira, nem que está apto para liquidação
bancária.
```
#

***📑 ÍNDICE***

| | |
|:---|:---|
| 1. [Visão geral](#visão-geral) | 9. [Como executar](#como-executar) |
| 2. [Arquitetura](#arquitetura) | 10. [Endpoints](#endpoints) |
| 3. [Tecnologias](#tecnologias) | 11. [Exemplos de uso](#exemplos-de-uso) |
| 4. [Pré-requisitos](#pré-requisitos) | 12. [Testes](#testes) |
| 5. [Configuração Docker](#configuração-docker) | 13. [Tratamento de erros](#tratamento-de-erros) |
| 6. [Configuração AWS](#configuração-aws) | 14. [Segurança](#segurança) |
| 7. [Configuração do projeto](#configuração-do-projeto) | 15. [Melhorias futuras](#melhorias-futuras) |
| 8. [Instalação](#instalação) | |

#
***1. Visão geral***

O projeto demonstra uma integração backend entre três partes:

1. Aplicação Java: recebe a solicitação, coordena as etapas e disponibiliza o endpoint para o
consumidor.

3. API externa FastAPI: recebe os dados do boleto e devolve as informações e o PDF em Base64.

4. Amazon S3: armazena o PDF e permite gerar uma URL temporária para download.
O objetivo é demonstrar comunicação HTTP entre serviços, transformação de DTOs, processamento de
Base64, armazenamento de objetos em nuvem e geração de URLs pré-assinadas.

#
***2. Arquitetura***

Os principais componentes e as integrações entre eles conectam o consumidor HTTP à aplicação Spring
Boot, que orquestra a chamada à FastAPI em Docker e o armazenamento no bucket Amazon S3

<img width="2862" height="1601" alt="arquitetura-geral" src="https://github.com/user-attachments/assets/6c594f63-c61a-439e-95d3-44f92308ec91" />

#
***2.1. Fluxo ponta a ponta***

A execução sequencial entre os componentes ocorre na seguinte ordem (referência visual original:
<img width="2862" height="1601" alt="fluxo-ponta-a-ponta" src="https://github.com/user-attachments/assets/4ce3ae56-5dc1-4d20-91bb-78839fddda4e" />

1. O consumidor envia POST /api/files/upload com os dados do boleto.
2. TicketUploadApi recebe o JSON e chama TicketService.
3. TicketService solicita ao TicketClient a geração do documento.
4. TicketClient utiliza WebClient para chamar POST /api/render/boleto na API externa.
5. A FastAPI retorna os dados do boleto e o PDF codificado em Base64.
6. TicketMapper converte a resposta externa em FileUploadRequest.
7. FileUploadService decodifica o Base64 para byte[] e gera uma chave única para o objeto.
8. S3StorageService envia os bytes para o bucket S3.
9. S3StorageService gera uma URL pré-assinada com validade de 15 minutos.
10. A aplicação retorna FileUploadResponse ao consumidor

#
***3. Tecnologias***

<img width="847" height="542" alt="image" src="https://github.com/user-attachments/assets/b5451636-9b5b-407f-abdd-9f9085dab9c5" />

#
***4. Pré-requisitos***

Antes de começar, instale ou disponibilize:

- JDK 21.
- Docker Desktop.
- AWS CLI.
- Conta AWS com acesso para criar bucket e usuário/papel IAM.
- IntelliJ IDEA ou outra IDE Java (opcional).
- Git (para clonar o repositório).

Verifique as instalações:
```bash
java -version
docker --version
aws --version
```
O projeto foi desenvolvido e testado em ambiente Windows com PowerShell. Os comandos Docker e AWS CLI também podem ser adaptados para Linux e macOS.

#
***5. Preparar a API externa com Docker***

A aplicação Java depende de uma API externa FastAPI para gerar o documento PDF.

Repositório da API externa: https://github.com/maxwbh/cobranca-api

***5.1. Iniciar o Docker Desktop**

Abra o Docker Desktop e aguarde até que o mecanismo Docker esteja em execução.

***5.2. Baixar e iniciar o container***

No PowerShell, execute:
```bash
docker run -d --name cobranca-api -p 8000:8000 ghcr.io/maxwbh/cobranca-api:latest
```

O comando cria o container cobranca-api , publica a porta 8000 do container na porta 8000 do computador e executa o serviço em segundo plano. A imagem será baixada se ainda não estiver
disponível localmente.

***5.3. Verificar o container***

```bash
docker ps
docker logs cobranca-api
Test-NetConnection localhost -Port 8000
```

O container deve aparecer ativo e a conectividade deve apresentar ***TcpTestSucceeded : True***

Se o container já existir e estiver parado:

```bash
docker start cobranca-api
```

***5.4. Abrir o Swagger da API externa***

Acesse http://localhost:8000/api/docs.

***5.5. Endpoint utilizado***
```bash
POST http://localhost:8000/api/render/boleto
Content-Type: application/json
```
Exemplo de payload:

```bash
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
```
A resposta bem-sucedida contém informações do boleto e o campo pdf_base64. A aplicação Java usa
esse conteúdo para reconstruir o arquivo binário.
