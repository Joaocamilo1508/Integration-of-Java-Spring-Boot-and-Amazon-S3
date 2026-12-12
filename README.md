# ****Integração Java Spring Boot 🍃 e Amazon S3 ☁️**** 

Backend desenvolvido com Java 21 e Spring Boot para integrar uma API externa de geração de boletos
e o Amazon S3. O fluxo recebe os dados do boleto, chama uma API FastAPI executada em Docker,
recebe o PDF codificado em Base64, decodifica o conteúdo, armazena o arquivo no S3 e devolve uma
URL pré-assinada com validade de 15 minutos.

#
```bash
Atenção:a API externa é utilizada para geração de documentos em modo offline. A geração de um PDF
não significa que o boleto foi registrado em uma instituição financeira, nem que está apto para liquidação
bancária.
```
#

***📑 ÍNDICE***

| | |
|:---|:---|
| 1. [Visão geral] | 9. [Como executar] |
| 2. [Arquitetura] | 10. [Endpoints] |
| 3. [Tecnologias] | 11. [Exemplos de uso] |
| 4. [Pré-requisitos] | 12. [Testes] |
| 5. [Configuração Docker] | 13. [Tratamento de erros] |
| 6. [Configuração AWS] | 14. [Segurança] |
| 7. [Configuração do projeto] | 15. [Melhorias futuras] |
| 8. [Instalação] | |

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

#
***6. Preparar a AWS e o bucket S3***

6.1. Criar o bucket
1. Acesse o Console AWS.
2. Abra Amazon S3 e selecione Create bucket.
3. Informe um nome globalmente único. Neste projeto foi utilizado ***spring-java-file-storage***.
4. Selecione a região 
***us-east-2 (US East - Ohio)*** .
5. Mantenha o bloqueio de acesso público habilitado.
6. Conclua a criação

Se o nome já estiver ocupado globalmente, escolha outro e atualize a configuração da aplicação e a
política IAM.

6.2. Criar uma identidade IAM

Não utilize as credenciais root da AWS na aplicação. Crie uma identidade dedicada, por exemplo
***spring-boot-s3-user*** , ou utilize uma role adequada ao ambiente de execução.

No IAM:

1. Abra Users.
2. Crie o usuário dedicado, caso esteja utilizando credenciais programáticas locais.
3. Crie uma política restrita ao bucket.
4. Associe a política à identidade.


6.3. Política de acesso

Exemplo de política para o bucket deste projeto:

```bash
{

  "Version": "2012-10-17",
  "Statement": [
  {
    "Sid": "AllowObjectUploadAndRead",
    "Effect": "Allow",
    "Action": ["s3:PutObject", "s3:GetObject"],
    "Resource": "arn:aws:s3:::spring-java-file-storage/*"
  }
  ]
}
```

- s3:PutObject : permite enviar objetos.
- s3:GetObject : permite acessar objetos e utilizar o fluxo de URLs pré-assinadas.

Não é necessário conceder ***s3:ListAllMyBuckets*** para o fluxo de upload e download deste projeto.

6.4. Manter o bucket privado

O bucket não precisa ser público. A aplicação gera URLs pré-assinadas que autorizam acesso temporário
ao objeto.

#
***7. Configurar credenciais AWS localmente***

Com o AWS CLI instalado, execute:

```bash
aws configure
```

Informe os dados da identidade IAM:

```bash
AWS Access Key ID: SUA_ACCESS_KEY
AWS Secret Access Key: SUA_SECRET_KEY
Default region name: us-east-2
Default output format: json
```

Valide a identidade:

```bash
aws sts get-caller-identity
```


7.1. Testar o upload antes de iniciar o Java

Crie um arquivo:

```bash
"Teste de upload para o S3" | Out-File -Encoding ascii teste.txt
```

Envie-o:

```bash
aws s3api put-object `
  --bucket spring-java-file-storage `
  --key teste.txt `--body .\teste.txt `
  --region us-east-2
```

Opcionalmente, verifique o objeto:

```bash
aws s3api head-object `
  --bucket spring-java-file-storage `
  --key teste.txt `
  --region us-east-2
```

#
***8. Configurar e executar a aplicação Java***

8.1. Clonar o repositório

```bash
git clone URL_DO_REPOSITORIO
cd NOME_DO_PROJETO
```

8.2. Configurar ***application.yaml***

```bash
external:
  ticket-api:
    base-url: http://localhost:8000
aws:
  s3:
    bucket-name: spring-java-file-storage
```


A região deve estar configurada no código de criação do ***S3Client*** e do ***S3Presigner*** , ou por
configuração equivalente. Neste projeto, a região utilizada é 
***us-east-2*** .

Não coloque Access Key ou Secret Key no YAML. Utilize o perfil AWS do CLI ou outro mecanismo seguro
suportado pelo SDK.

8.3. Compilar e executar os testes
```bash
.\gradlew.bat clean build
```

8.4. Iniciar a aplicação

```bash
.\gradlew.bat bootRun
```

Os exemplos deste documento consideram a aplicação na porta padrão ***8080*** .

#
***9. Consumir o endpoint***

A aplicação disponibiliza:

```bash
POST http://localhost:8080/api/files/upload
Content-Type: application/json
```

Exemplo de corpo:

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

9.1. Swagger da aplicação

Acesse ***http://localhost:8080/swagger-ui/index.html***.

Localize ***POST /api/files/upload***, clique em Try it out, informe o JSON e execute.

#
***10. Entender a resposta***

Exemplo de resposta HTTP 200:

```bash
{
  "fileName": "ticket.pdf",
  "objectKey": "ff3f74bd-73a9-4fe1-aadf-3437ec487aaa-ticket.pdf",
  "url": "https://spring-java-file-storage.s3.us-east-2.amazonaws.com/...",
  "expiresInMinutes": 15
}
```
<img width="682" height="192" alt="image" src="https://github.com/user-attachments/assets/92799ee0-c44a-4a2a-950d-5412271400e0" />

O ***FileUploadService*** decodifica o Base64 e gera uma chave com UUID, evitando colisões entre
arquivos com o mesmo nome. O ***S3StorageService*** usa essa chave para armazenar o objeto.

A URL é assinada para uma operação ***GetObject*** e expira em 15 minutos. O objeto continua no bucket
depois da expiração; somente o link deixa de funcionar. Uma nova URL pode ser gerada a partir do
***objectKey***.

Trate a URL como uma credencial temporária: não publique o link completo em logs, commits ou
mensagens públicas.

#
***11. Estrutura e responsabilidades***

<img width="655" height="262" alt="image" src="https://github.com/user-attachments/assets/7de33cb0-90b0-43e9-a99b-b94686892db0" />


11.1. Caminho dos DTOs

<img width="657" height="56" alt="image" src="https://github.com/user-attachments/assets/a0cbe0c4-2697-412a-9bce-34127be9ded2" />

A transformação da resposta externa fica concentrada no mapper, reduzindo o acoplamento entre o
contrato da API externa e o serviço de armazenamento.

#
***12. Testes automatizados***

JUnit 5 e Mockito são utilizados para testar os componentes isoladamente, simulando dependências
externas. Os testes unitários não precisam chamar a FastAPI real nem realizar operações reais no S3.

Classes testadas:

- ***TicketUploadApiTest***
- ***TicketClientTest***
- ***TicketServiceTest***
- ***FileUploadServiceTest***
- ***S3StorageServiceTest***

Execute todos os testes:

```bash
.\gradlew.bat test
```

Execute uma classe específica:

```bash
.\gradlew.bat test --tests "*TicketServiceTest"
```

Relatório de execução:

```bash
build/reports/tests/test/index.html
```

#
***13. Segurança e boas práticas***

- Nunca versione Access Keys ou Secret Keys.
- Não utilize o usuário root da AWS na aplicação.
- Mantenha o bloqueio de acesso público do bucket.
- Restrinja as permissões IAM ao bucket e às operações necessárias.
- Não exponha URLs pré-assinadas em logs ou repositórios.
- Defina uma expiração adequada para os links temporários.
- Evite registrar dados pessoais ou financeiros.
- Utilize perfis, variáveis de ambiente ou roles para fornecer credenciais.
- Considere políticas de retenção e remoção dos documentos.

#
***14. Solução de problemas***

Container não inicia ou porta 8000 não responde

```bash
docker ps -a
docker logs cobranca-api
Test-NetConnection localhost -Port 8000
```

Se o container já existir e estiver parado:

```bash
docker start cobranca-api
```

Erro de conexão com a API externa. Confira a URL:

```bash
external:
ticket-api:
base-url: http://localhost:8000
```

Confirme também o método ***POST*** e o caminho ***/api/render/boleto*** .

Erro de acesso ao S3 

Confira nome do bucket, região, credenciais e política IAM. Comandos úteis:

```bash
aws sts get-caller-identity
aws s3api head-bucket --bucket spring-java-file-storage --region us-east-2
```

URL pré-assinada não abre

Verifique se o link expirou, se o objeto existe, se a região está correta e se a identidade que assinou a
URL ainda possui permissão para 
***GetObject*** .

#
***15. Melhorias futuras***

- Padronizar o tratamento de erros da API externa e da AWS.
- Adicionar validações com Bean Validation.
- Configurar timeouts e retry para chamadas HTTP.
- Implementar logs estruturados e rastreabilidade.
- Adicionar métricas e monitoramento.
- Criar testes de integração em ambientes controlados.
- Implementar processamento assíncrono para cenários de maior volume.
- Definir políticas de retenção e lifecycle para objetos no S3.

#
***Considerações finais***

O projeto demonstra um fluxo backend completo de integração entre Java, Spring Boot, serviços HTTP e
armazenamento em nuvem. A separação de responsabilidades facilita a manutenção, a evolução e os
testes de cada componente.


