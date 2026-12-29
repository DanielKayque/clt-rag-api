# CLT RAG API

API REST para responder perguntas sobre direitos trabalhistas em linguagem natural, com base no texto da CLT e citando os artigos usados na resposta.

> 🚧 **Projeto em construção.** Já é possível cadastrar uma norma e indexar seus artigos com embeddings. A busca e o endpoint de perguntas ainda não existem: são os próximos passos.

## Propósito

A CLT é pública, mas difícil de consultar: quem pergunta "posso dividir minhas férias em três partes?" não sabe que a resposta está no art. 134. A busca por palavra-chave ajuda pouco, porque a pergunta e a lei usam termos diferentes.

O projeto usa **RAG** (*Retrieval-Augmented Generation*) para aproximar as duas coisas. Os objetivos são:

- responder apenas com base nos artigos encontrados, sempre indicando a fonte;
- dizer que não encontrou base suficiente, em vez de inventar uma resposta;
- não usar dispositivos revogados;
- medir a qualidade da busca com um conjunto de perguntas de referência.

É também um projeto de estudo: a divisão dos textos, a busca vetorial em SQL e a montagem do prompt são feitas no próprio projeto, sem usar uma abstração pronta de RAG.

## Como funciona

```mermaid
flowchart LR
    subgraph Indexação["Indexação (pronta)"]
        A[Texto da CLT] --> B[Divisão por artigo] --> C[bge-m3] --> D[(PostgreSQL + pgvector)]
    end
    subgraph Pergunta["Pergunta (planejada)"]
        E[Pergunta] --> F[bge-m3] --> G[Busca por similaridade] --> H[gemma3:4b] --> I[Resposta com artigos citados]
    end
    D --> G
```

O modelo de linguagem não terá acesso ao banco: ele receberá no prompt o texto dos artigos que a busca encontrar.

## Tecnologias

| Camada | Tecnologia |
|---|---|
| Linguagem | Java 25 |
| Framework | Spring Boot 4.2, Spring AI 2.1 |
| Banco | PostgreSQL 17 com pgvector |
| Acesso a dados | JDBC |
| Migrations | Flyway |
| Embeddings | `bge-m3` (1.024 dimensões), via Ollama |
| Geração de texto (planejada) | `gemma3:4b`, via Ollama |
| Testes | JUnit e Testcontainers |

Os modelos rodam localmente, então não é preciso chave de API.

## Como executar

Pré-requisitos: JDK 25, Docker e [Ollama](https://ollama.com/download).

1. Baixe o modelo de embeddings:

   ```bash
   ollama pull bge-m3
   ```

   O `gemma3:4b` só será necessário quando o endpoint de perguntas existir.

2. Com o Docker aberto, inicie a aplicação:

   ```bash
   ./gradlew bootRun
   ```

   No Windows, use `.\gradlew.bat bootRun`.

O Spring Boot sobe o PostgreSQL pelo `compose.yaml`, e o Flyway cria as tabelas. A API fica em `http://localhost:8080` e o banco, em `localhost:5435`.

Se o Ollama estiver em outro endereço, defina a variável `OLLAMA_BASE_URL`.

Para rodar os testes, com o Docker aberto e o Ollama em execução com o `bge-m3`:

```bash
./gradlew test
```

## Endpoints disponíveis

### Cadastrar uma norma

```http
POST /documents
Content-Type: application/json

{
  "title": "Consolidação das Leis do Trabalho",
  "documentType": "Decreto-Lei",
  "sourceUrl": "https://www.planalto.gov.br/ccivil_03/decreto-lei/del5452.htm",
  "collectedAt": "2026-12-28"
}
```

Responde `201 Created` com `id`, `title` e `documentType`.

### Indexar os artigos

```http
POST /documents/{documentId}/articles
Content-Type: application/json

{
  "text": "Art. 129 - Todo empregado terá direito anualmente ao gozo de um período de férias, sem prejuízo da remuneração."
}
```

O texto é dividido por artigo, e cada um é salvo com seu embedding. Cada artigo precisa começar em uma nova linha, no formato `Art. 129`. Responde `201 Created`, sem corpo.

Os artigos de férias usados no desenvolvimento estão em [`clt-ferias.txt`](src/main/resources/corpus/clt-ferias.txt).

### Erros

Os erros tratados pela API têm os campos `code` e `message`:

| Status | Quando acontece |
|---|---|
| `400` | Campo obrigatório ausente, JSON inválido ou `documentId` inválido |
| `422` | Nenhum artigo encontrado no texto |
| `503` | Falha ao gerar os embeddings |

## Modelo de dados

- **`document`**: a norma de origem, com título, tipo, URL da fonte e data de coleta.
- **`document_chunk`**: cada trecho da norma, com referência (ex.: `Art. 134`), texto, indicação de vigência e embedding.

Convenções: nomes em inglês, em `snake_case`, e chaves primárias do tipo `UUID`.

## Roadmap

### Pronto

- [x] Estrutura do projeto, banco com pgvector e migrations
- [x] Cadastro de normas
- [x] Divisão do texto por artigo e indexação com embeddings
- [x] Tratamento global de erros

### Próximos passos

- [ ] Busca por similaridade
- [ ] Endpoint de perguntas, com resposta e artigos citados
- [ ] Avaliação da busca (recall@k e MRR)

### Melhorias na indexação

- [ ] **Transação mais curta:** gerar todos os embeddings antes de abrir a transação, para não prender uma conexão do banco enquanto o modelo trabalha. A gravação continua sendo tudo ou nada.
- [ ] **Sem artigos duplicados:** impedir que o mesmo artigo seja salvo duas vezes na mesma norma, respondendo `409 Conflict`. Hoje, reenviar um texto duplica os artigos.

### Ideias futuras

- [ ] CLT completa e art. 7º da Constituição
- [ ] Busca híbrida (textual e vetorial)
- [ ] Histórico de redações, para guardar a versão antiga e a atual de um mesmo artigo

## Aviso

Projeto educacional e em construção. As respostas são informativas, podem conter erros e não substituem a orientação de um advogado.
