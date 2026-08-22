# Rotas Hortolândia

Aplicação web que calcula a **rota mais curta entre dois pontos** na malha viária real de Hortolândia (SP), usando o algoritmo de **Dijkstra** sobre um grafo construído a partir de dados do **OpenStreetMap**. Permite também **bloquear/desbloquear ruas** dinamicamente e recalcular a rota, simulando obras, acidentes ou trânsito.

## Como funciona

- O grafo viário (nós = cruzamentos, arestas = trechos de rua) é extraído de um export do OpenStreetMap (`hortolandia.json`, via Overpass API) e importado para o PostgreSQL na primeira inicialização da aplicação.
- O peso de cada aresta é a distância real entre os dois pontos, calculada pela **fórmula de Haversine** (distância geodésica).
- O backend expõe uma API REST em Spring Boot que roda **Dijkstra** para encontrar o caminho de menor distância entre dois nós.
- O frontend (Leaflet.js) desenha o mapa, deixa o usuário clicar em dois pontos, mostra a rota calculada e permite bloquear ruas clicando nelas.

## Tecnologias

- **Backend:** Java 17, Spring Boot 3 (Web, Data JPA), PostgreSQL
- **Algoritmo:** Dijkstra (menor caminho em grafo ponderado)
- **Frontend:** HTML/CSS/JS + Leaflet.js (mapa interativo)
- **Dados:** OpenStreetMap / Overpass API

## Vídeo de demonstração

[![Assista à demonstração no YouTube](https://img.youtube.com/vi/8vHxoLUHRpU/maxresdefault.jpg)](https://youtu.be/8vHxoLUHRpU)

*Clique na imagem para assistir: cálculo de rota, busca por nome de rua e bloqueio de rua com recálculo automático.*

## Screenshots

**Rota calculada entre dois pontos** (Dijkstra em ação — distância e tempo estimado no painel):

![Rota calculada](assets/rota-calculada.png)

**Bloqueio de rua** — clicando numa rua ela fica vermelha/tracejada e passa a ser ignorada no cálculo da rota:

![Rua bloqueada](assets/rua-bloqueada.png)

**Visão geral da malha viária de Hortolândia** carregada no mapa:

![Mapa geral](assets/mapa-geral.png)

## Estrutura do projeto

```
src/main/java/com/example/demo/
├── DemoApplication.java        # Entry point Spring Boot
├── model/
│   ├── Node.java                # Cruzamento (nó do grafo)
│   └── Edge.java                 # Trecho de rua (aresta do grafo, com peso e status bloqueada)
├── dto/
│   ├── PontoRota.java             # Ponto retornado numa rota calculada
│   └── SegmentoRua.java           # Segmento de rua para desenhar no mapa
├── repository/
│   ├── NodeRepository.java
│   └── EdgeRepository.java
├── service/
│   └── RotaService.java           # Implementação do Dijkstra
├── importer/
│   └── MapImporter.java           # Importa hortolandia.json para o banco na 1ª execução
└── controller/
    ├── RotaController.java        # GET /rota — calcula rota entre dois nós
    ├── RuaController.java          # GET /ruas, POST /ruas/bloquear, /ruas/desbloquear
    ├── NoController.java           # GET /nodes/proximo — acha o nó mais próximo de uma coordenada
    └── BuscaController.java        # GET /buscar/rua — busca pontos por nome de rua

src/main/resources/
├── hortolandia.json             # Dados do grafo viário (OpenStreetMap)
├── application.properties        # Configuração do banco (via variáveis de ambiente)
└── static/index.html             # Frontend (mapa Leaflet)
```

## Pré-requisitos

- Java 17+
- Maven (ou usar o `./mvnw` incluso)
- PostgreSQL 14+

## Como rodar

1. Crie o banco:

   ```bash
   createdb hortolandia
   ```

2. Configure as credenciais do banco por **variáveis de ambiente** (nunca ficam no código):

   | Variável       | Obrigatória | Padrão        |
   |----------------|-------------|---------------|
   | `DB_HOST`      | não         | `localhost`   |
   | `DB_PORT`      | não         | `5432`        |
   | `DB_NAME`      | não         | `hortolandia` |
   | `DB_USER`      | não         | `postgres`    |
   | `DB_PASSWORD`  | **sim**     | —             |

   No terminal (Linux/macOS):
   ```bash
   export DB_PASSWORD=sua_senha
   ```
   No IntelliJ: **Run → Edit Configurations → Environment variables** e adicione `DB_PASSWORD=sua_senha`.

3. Rode a aplicação:

   ```bash
   ./mvnw spring-boot:run
   ```
   ou pelo IntelliJ, executando `DemoApplication.java`.

   Na primeira execução, o `MapImporter` importa automaticamente os nós e ruas de `hortolandia.json` para o banco (isso é pulado nas próximas vezes).

4. Acesse `http://localhost:8080` no navegador.

## Endpoints da API

| Método | Rota                | Descrição                                          |
|--------|----------------------|-----------------------------------------------------|
| GET    | `/rota`               | Calcula a rota entre `origem` e `destino` (IDs dos nós) |
| GET    | `/ruas`                | Lista todos os segmentos de rua (para desenhar no mapa) |
| POST   | `/ruas/bloquear`       | Bloqueia a rua entre `origem` e `destino`             |
| POST   | `/ruas/desbloquear`    | Desbloqueia a rua entre `origem` e `destino`          |
| GET    | `/nodes/proximo`       | Retorna o nó mais próximo de uma coordenada `lat`/`lon` |
| GET    | `/buscar/rua`          | Busca pontos por nome de rua                          |

## Licença

Projeto acadêmico, livre para uso e estudo. Dados de mapa © colaboradores do OpenStreetMap.
