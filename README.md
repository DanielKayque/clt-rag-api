# CLT RAG API

API REST que responde perguntas sobre direitos trabalhistas em linguagem natural, com base no texto da CLT e citando os artigos usados na resposta.

> **Status:** em desenvolvimento. A base do projeto (banco, migrations e integração com o Ollama) está pronta; a indexação e o endpoint de perguntas são os próximos passos.

## Propósito

A CLT é pública, mas difícil de consultar: quem pergunta "posso dividir minhas férias em três partes?" não sabe que a resposta está no art. 134. A busca por palavra-chave ajuda pouco, porque a pergunta e a lei usam termos diferentes.

O projeto usa **RAG** (*Retrieval-Augmented Generation*) para aproximar as duas coisas. Os objetivos são:

- responder apenas com base nos artigos encontrados, sempre indicando a fonte;
- dizer que não encontrou base suficiente, em vez de inventar uma resposta;
- não usar dispositivos revogados;
- medir a qualidade da busca com um conjunto de perguntas de referência.

É também um projeto de estudo: a divisão dos textos, a busca vetorial em SQL e a montagem do prompt são implementadas no próprio projeto, sem usar uma abstração pronta de RAG.

## Como vai funcionar

```mermaid
flowchart LR
    subgraph Indexação
        A[Texto da CLT] --> B[Divisão por artigo] --> C[bge-m3] --> D[(PostgreSQL + pgvector)]
    end
    subgraph Pergunta
        E[Pergunta] --> F[bge-m3] --> G[Busca por similaridade] --> H[gemma3:4b] --> I[Resposta com artigos citados]
    end
    D --> G
```

O modelo de linguagem não acessa o banco: ele recebe no prompt o texto dos artigos que a busca encontrou.

## Tecnologias

| Camada | Tecnologia |
|---|---|
| Linguagem | Java 25 |
| Framework | Spring Boot 4.2, Spring AI 2.1 |
| Banco | PostgreSQL 17 com pgvector |
| Acesso a dados | JDBC |
| Migrations | Flyway |
| Embeddings | `bge-m3` (1.024 dimensões), via Ollama |
| Geração de texto | `gemma3:4b`, via Ollama |
| Testes | JUnit e Testcontainers |

Os modelos rodam localmente, então não é preciso chave de API.

## Como executar

Pré-requisitos: JDK 25, Docker e [Ollama](https://ollama.com/download).

1. Baixe os modelos:

   ```bash
   ollama pull bge-m3
   ollama pull gemma3:4b
   ```

2. Com o Docker aberto, inicie a aplicação:

   ```bash
   ./gradlew bootRun
   ```

   No Windows, use `.\gradlew.bat bootRun`.

O Spring Boot sobe o PostgreSQL pelo `compose.yaml`, e o Flyway cria as tabelas. A API fica em `http://localhost:8080` e o banco, em `localhost:5435`.

Se o Ollama estiver em outro endereço, defina a variável `OLLAMA_BASE_URL`.

Para rodar os testes, com o Docker aberto:

```bash
./gradlew test
```

## Modelo de dados

- **`document`**: a norma de origem, com título, tipo, URL da fonte e data de coleta.
- **`document_chunk`**: cada trecho da norma, com referência (ex.: `Art. 134`), texto, indicação de vigência e embedding.

Convenções: nomes em inglês, em `snake_case`, e chaves primárias do tipo `UUID`.

## Roadmap

- [x] Estrutura do projeto, banco com pgvector e migrations
- [ ] Indexação dos artigos de férias da CLT
- [ ] Busca por similaridade
- [ ] Endpoint `POST /perguntas`, com resposta e artigos citados
- [ ] Avaliação da busca (recall@k e MRR)
- [ ] CLT completa e art. 7º da Constituição
- [ ] Busca híbrida (textual e vetorial)

## Aviso

Projeto educacional. As respostas são informativas, podem conter erros e não substituem a orientação de um advogado.
