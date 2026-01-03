# Ollama Spring AI

A simple Spring Boot REST API that forwards a prompt to a local Ollama model and returns the generated text. The endpoint is `GET /api/ask`, which delegates to a small service that wraps Spring AI's `OllamaChatModel`.

## What It Does

- Exposes `GET /api/ask?prompt=...`
- Calls Ollama at `http://127.0.0.1:11434`
- Returns the model response body as plain text

## Architecture

![Architecture diagram](docs/architecture.svg)

Source (Mermaid): `docs/architecture.mmd`

## Sequence Diagram

![Sequence diagram](docs/sequence.svg)

Source (PlantUML): `docs/sequence.puml`

## CI/CD Flow

![CI/CD flow diagram](docs/ci-cd.svg)

Source (PlantUML): `docs/ci-cd.puml`

## How to render diagrams

Mermaid (architecture):

```bash
mmdc -i docs/architecture.mmd -o docs/architecture.svg -b white
```

PlantUML (sequence):

```bash
plantuml -tsvg docs/sequence.puml
```

PlantUML (CI/CD flow):

```bash
plantuml -tsvg docs/ci-cd.puml
```

Notes:
- SVG outputs are vector and high-definition by default.
- If you need PNGs, add `-s 2` (or higher) to increase scale, e.g. `plantuml -tpng -s 2 docs/sequence.puml`.

## Requirements

- Java 25
- Ollama running locally with a model installed (configured in `src/main/resources/application.yml`)

## Ollama setup and model download

1) Install and start Ollama (see https://ollama.com for platform-specific install steps).
2) Pull a model (example):

```bash
ollama pull qwen2.5:7b
```

3) Verify the model is available:

```bash
ollama list
```

4) Update the configured model if needed:

`src/main/resources/application.yml` → `spring.ai.ollama.chat.options.model`

## Run

```bash
./gradlew bootRun
```

## Test

```bash
./gradlew test
```

## Example

```bash
curl "http://127.0.0.1:8080/api/ask?prompt=Hello"
```

Response (example):

```json
{"prompt":"Hello","answer":"Hello! How can I assist you today?","model":"qwen2.5:7b","domain":null}
```

Response headers (example):

```text
X-Request-Id: 9f2c8a5c-2a54-4b1a-9f23-1b2f5d9f0c0d
```

```bash
curl -G "http://127.0.0.1:8080/api/ask" \
  --data-urlencode "prompt=What Can you do for me? and why should I trust you"
```

Response (example):

```json
{"prompt":"What Can you do for me? and why should I trust you","answer":"I can answer questions, summarize information, and help you reason through tasks...","model":"qwen2.5:7b","domain":null}
```

### Domain and model selection

```bash
curl -G "http://127.0.0.1:8080/api/ask" \
  --data-urlencode "prompt=Give me a quick sports recap" \
  --data-urlencode "domain=sports"
```

Response (example):

```json
{"prompt":"Give me a quick sports recap","answer":"Here is a quick sports recap...","model":"llama3.2:3b","domain":"sports"}
```

```bash
curl -G "http://127.0.0.1:8080/api/ask" \
  --data-urlencode "prompt=Explain transformer attention" \
  --data-urlencode "model=qwen2.5:7b"
```

Response (example):

```json
{"prompt":"Explain transformer attention","answer":"Transformer attention lets each token weight other tokens when computing context...","model":"qwen2.5:7b","domain":null}
```

```bash
curl "http://127.0.0.1:8080/api/models"
```

Response (example):

```json
{"defaultModel":"qwen2.5:7b","domains":{"sports":"llama3.2:3b","medical":"qwen2.5:14b","science":"phi3:mini","ai":"qwen2.5:7b"},"supportedModels":["qwen2.5:7b","llama3.2:3b","qwen2.5:14b","phi3:mini"]}
```

If you pass an unknown `model` or `domain`, the API returns `400 Bad Request` with a JSON body that includes the supported values.

```json
{"status":400,"message":"Unsupported model. Supported models: qwen2.5:7b, llama3.2:3b, qwen2.5:14b, phi3:mini"}
```

The same request id is also returned in the `X-Request-Id` response header for tracing.
