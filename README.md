# API de Orçamento Inteligente

API REST de controle financeiro com **Spring Boot 4.2, Spring AI 2.1, Ollama, Vosk, Piper e H2**. Permite cadastrar receitas e despesas, consultar o orçamento e executar operações por linguagem natural ou voz.

## Arquitetura e fluxo

- **Spring MVC / REST:** endpoints da aplicação.
- **Spring Data JPA + H2:** persistência financeira.
- **Spring AI ChatClient:** interpreta mensagens em português.
- **Spring AI Tool Calling:** ferramentas Java executam operações reais no serviço financeiro.
- **Vosk:** converte áudio WAV em texto localmente (Speech-to-Text).
- **Piper:** sintetiza a resposta em WAV (Text-to-Speech).
- **Ollama:** executa o modelo de linguagem local, sem chave de API.

Fluxo de voz: WAV recebido → transcrição Vosk → interpretação pelo ChatClient → eventual execução de ferramentas financeiras → síntese Piper → JSON com transcrição, resposta e áudio Base64.

## Requisitos

- JDK 25 e Maven 3.6.3+
- Ollama instalado e em execução
- Modelo Ollama com suporte a tool calling (exemplo: `qwen2.5:3b`)
- Modelo Vosk em português
- Piper e modelo de voz em português do Brasil

## Preparar os serviços locais

### 1. Ollama

```bash
docker compose up -d
# aguarde o container iniciar
docker exec -it orcamento-ollama ollama pull qwen2.5:3b
```

Também é possível instalar e executar o Ollama diretamente no sistema com `ollama pull qwen2.5:3b` e `ollama serve`.

Se o Ollama estiver em outro endereço, defina `OLLAMA_BASE_URL`. Para trocar o modelo, defina `OLLAMA_MODEL`.

### 2. Vosk (transcrição)

Baixe um modelo português, por exemplo `vosk-model-small-pt-0.3`, e extraia-o em `models/vosk-model` na raiz do projeto. O diretório deve conter os arquivos internos do modelo.

Modelos oficiais: https://alphacephei.com/vosk/models

O endpoint recebe WAV válido. A aplicação tenta converter o áudio para PCM mono, 16 kHz com Java Sound antes de enviar ao Vosk.

### 3. Piper (síntese)

Instale o Piper conforme as instruções oficiais: https://github.com/rhasspy/piper

```bash
python -m pip install piper-tts
```

Baixe uma voz compatível em português do Brasil e coloque o arquivo `.onnx` em `models/pt_BR-faber-medium.onnx`, junto do respectivo `.onnx.json`. Ajuste `PIPER_MODEL_PATH` se usar outra voz.

## Executar a API

```bash
./mvnw clean verify
./mvnw spring-boot:run
```

No Windows, use `mvnw.cmd`. A API inicia em `http://localhost:8080`.

O H2 é persistido em `./data/orcamento`. Console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:file:./data/orcamento`, usuário `sa`, senha vazia).

## Endpoints REST

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/api/transacoes` | Cadastra receita ou despesa |
| GET | `/api/transacoes` | Lista movimentações |
| GET | `/api/transacoes/{id}` | Consulta movimentação |
| PUT | `/api/transacoes/{id}` | Atualiza movimentação |
| DELETE | `/api/transacoes/{id}` | Exclui movimentação |
| GET | `/api/transacoes/resumo?inicio=2026-01-01&fim=2026-12-31` | Receitas, despesas e saldo do período |
| GET | `/api/transacoes/resumo/atual` | Resumo do mês atual até hoje |
| POST | `/api/assistente/chat` | Chat com Tool Calling |
| POST | `/api/audio/comando` | Transcreve, interpreta e retorna áudio |

### Cadastrar despesa

```bash
curl -X POST http://localhost:8080/api/transacoes \
  -H "Content-Type: application/json" \
  -d '{"descricao":"Mercado","valor":125.90,"tipo":"DESPESA","categoria":"Alimentação","data":"2026-12-08"}'
```

### Conversar com o assistente

```bash
curl -X POST http://localhost:8080/api/assistente/chat \
  -H "Content-Type: application/json" \
  -d '{"mensagem":"Registre uma despesa de 45 reais com almoço hoje na categoria alimentação."}'
```

O modelo deve acionar `registrarTransacao`, que chama o serviço de domínio e persiste no H2.

### Enviar áudio

```bash
curl -X POST http://localhost:8080/api/audio/comando \
  -F "arquivo=@comando.wav"
```

A resposta contém `transcricao`, `resposta`, `formatoAudio` e `audioBase64`.

## Variáveis de ambiente

| Variável | Padrão | Finalidade |
|---|---|---|
| `OLLAMA_BASE_URL` | `http://localhost:11434` | Endereço Ollama |
| `OLLAMA_MODEL` | `qwen2.5:3b` | Modelo de linguagem |
| `VOSK_MODEL_PATH` | `./models/vosk-model` | Diretório Vosk |
| `PIPER_EXECUTABLE` | `piper` | Executável Piper |
| `PIPER_MODEL_PATH` | `./models/pt_BR-faber-medium.onnx` | Modelo de voz |

**Observação:** os modelos Vosk e Piper não são incluídos no Git por causa do tamanho. É necessário baixá-los no ambiente de execução. O Ollama também precisa estar acessível. Sem esses serviços/modelos, os endpoints de IA e áudio não completam o fluxo; os endpoints financeiros REST continuam independentes deles.
