# Apresentação - Le Cheff

| # | Parte | 
|---|-------|
| 1 | Proposta | 
| 2 | Banco de dados | 
| 3 | DAO | 
| 4 | Servlets | 
| 5 | Páginas de erro | 
| 6 | JSP | 
| 7 | Telas |

---

## 1. Proposta

**O que falar**

Proposta do programa, um sistema para um Cheff de cozinha que trabalha sendo contratado para ir na casa das pessoas e 
cozinhar para elas pratos pré-definidos.

---

## 2. Banco de dados

- São 5 tabelas e 3 relacionamentos.
- Um **cliente** faz vários **pedidos**.
- O **cheff** não se relaciona com ninguém: ele só faz login.
- As imagens não ficam no banco. O banco guarda só o **nome do arquivo**, e o arquivo fica na pasta `uploads/`.

```mermaid
erDiagram
    CLIENTE ||--o{ PEDIDO : "faz"
    PEDIDO ||--o{ PEDIDOPRATO : "tem"
    PRATO ||--o{ PEDIDOPRATO : "aparece em"

    CLIENTE {
        int id PK
        string nome
        int idade
        string email UK
        string senha
        string telefone
    }

    PEDIDO {
        int id PK
        string cliente_email FK
        string endereco
        int qnt_pessoas
        datetime data_hora
        string observacoes
        string status
        string imagem_cozinha
    }

    PEDIDOPRATO {
        int pedido_id PK, FK
        int prato_id PK, FK
    }

    PRATO {
        int id PK
        string nome
        string descricao
        string categoria
        string imagem
    }

    CHEFF {
        string email PK
        string senha
    }
```

**Onde olhar:** `database/database_construct.sql`

---

## 3. DAO

**O que falar**
- DAO (Data Access Object) é a classe que conversa com o banco. Cada tabela tem o seu DAO.
- Todos herdam do **BaseDAO**, que guarda a configuração do banco e tem dois métodos:
  - `getConnection()` abre a conexão;
  - `mostrarErro()` imprime o erro no console.

```mermaid
classDiagram
    BaseDAO <|-- ClienteDAO
    BaseDAO <|-- CheffDAO
    BaseDAO <|-- PratoDAO
    BaseDAO <|-- PedidoDAO

    class BaseDAO {
        <<abstract>>
        #getConnection() Connection
        #mostrarErro(SQLException e)
    }

    class ClienteDAO {
        +inserirCliente(Cliente)
        +buscarCliente(String email)
    }

    class CheffDAO {
        +buscarCheff(String email)
    }

    class PratoDAO {
        +inserirPrato(Prato)
        +buscarPrato(int id)
        +listarPratos()
        +atualizarPrato(Prato)
        +removerPrato(int id)
        +removerTodosPratos()
    }

    class PedidoDAO {
        +inserirPedido(Pedido)
        +buscarUltimoId()
        +adicionarPratoAoPedido(int pedidoId, int pratoId)
        +listarPedidos()
        +listarPedidosDoCliente(String email)
        +buscarPratosDoPedido(int pedidoId)
        +atualizarStatus(int id, String status)
    }
```

---

## 4. Servlets

**O que falar**
- O servlet recebe a requisição do navegador, chama o DAO e decide a resposta.
- **Ciclo de vida:** `init()` roda uma vez quando o Tomcat cria o servlet; `service()` roda a cada requisição; `destroy()` roda quando o Tomcat desliga.
- Cada método HTTP vira uma operação: **POST** cadastra, **GET** consulta, **PUT** altera e **DELETE** remove.

**Endpoints**

| Método | Caminho | Servlet | O que faz |
|--------|---------|---------|-----------|
| POST | `/login` | `LoginServlet` | Faz login e encaminha para a área do cheff ou do cliente |
| GET | `/logout` | `LogoutServlet` | Apaga a sessão e volta para o `index.jsp` |
| POST | `/clientes` | `ClienteServlet` | Cadastra um cliente |
| GET / POST | `/area_cheff` | `AreaCheffServlet` | Busca pratos e pedidos e abre `area_cheff.jsp` |
| GET / POST | `/area_cliente` | `AreaClienteServlet` | Busca pratos e os pedidos do cliente logado e abre `area_cliente.jsp` |
| POST | `/pratos` | `PratoServlet` | Cadastra um prato com imagem |
| GET | `/pratos?id=` | `PratoServlet` | Consulta um prato |
| PUT | `/pratos` | `PratoServlet` | Altera um prato |
| DELETE | `/pratos?id=` | `PratoServlet` | Remove um prato |
| DELETE | `/pratos?acao=todos` | `PratoServlet` | Remove todos os pratos |
| POST | `/pedidos` | `PedidoServlet` | Cliente faz um pedido com foto e pratos |
| PUT | `/pedidos` | `PedidoServlet` | Cheff altera o status de um pedido |
| GET | `/arquivos?pasta=&arquivo=` | `ArquivoServlet` | Mostra ou baixa uma imagem de `uploads/` |

**Onde olhar:** `src/main/java/com/lecheff/servlets/`. O `PratoServlet.java` tem os 4 métodos (POST, GET, PUT e DELETE).

---

## 5. Páginas de erro

**O que falar**
- Quando algo dá errado no login ou no cadastro, o servlet encaminha para uma página JSP de erro com `req.getRequestDispatcher("pagina.jsp").forward(req, resp)`.
- Nas outras operações, o servlet devolve uma página simples com a mensagem.

**Páginas de erro (pasta `web/erro/`)**

| Página | Quando aparece | Quem encaminha |
|--------|----------------|----------------|
| `login_invalido.jsp` | Email ou senha errados | `LoginServlet` |
| `email_cadastrado.jsp` | Cadastro com email que já existe | `ClienteServlet` |
| `erro_cadastro.jsp` | Erro no banco ao cadastrar o cliente | `ClienteServlet` |

**Mensagens de erro dos servlets**

| Servlet | Mensagem | Quando |
|---------|----------|--------|
| `PratoServlet` | Erro ao cadastrar o prato. | Falha no banco |
| `PratoServlet` | Prato não encontrado. | Id que não existe (consultar, alterar ou remover) |
| `PratoServlet` | Id inválido. | Id que não é número |
| `PratoServlet` | Não havia pratos para remover. | "Remover todos" sem pratos cadastrados |
| `PedidoServlet` | Faça login novamente. | Sessão expirou (ou o Tomcat foi reiniciado) |
| `PedidoServlet` | Erro ao realizar o pedido. | Falha no banco |
| `PedidoServlet` | Pedido não encontrado. | Alterar status de um pedido que não existe |
| Upload (`UploadBeanSeguro`) | Selecione uma imagem. | Formulário sem imagem |
| Upload (`UploadBeanSeguro`) | Imagem muito grande: ... (Máx: 5MB) | Imagem maior que 5 MB |
| Upload (`UploadBeanSeguro`) | Extensão não permitida: ... | Arquivo que não é PNG ou JPG |
| `ArquivoServlet` | Pasta inválida. | Pasta diferente de `pratos` ou `cozinhas` |
| `ArquivoServlet` | Arquivo não informado. | Link sem o nome do arquivo |
| `ArquivoServlet` | Arquivo não encontrado. | Imagem que não existe em `uploads/` |

**Onde olhar:** `web/erro/`, `LoginServlet.java` e `ClienteServlet.java`

---

## 6. JSP

**O que falar**
- JSP é HTML com partes em Java, processado pelo Tomcat antes de chegar no navegador.
- **Componentes reutilizáveis:** o header e o footer ficam em `web/components/` e entram em todas as páginas com `<jsp:include>`.
- **Diretivas:** `<%@ page contentType=... pageEncoding="UTF-8" %>` define o encoding e `<%@ page import=... %>` importa classes Java.
- **Receber dados do servlet:** o servlet busca no banco e guarda a lista com `req.setAttribute("pratos", ...)`. A JSP pega com `request.getAttribute("pratos")` e monta a tela com um `for`. A JSP só exibe; quem busca é o servlet.
- **Scriptlet e expressão:** `<% for (...) { %>` repete um pedaço de HTML; `<%= prato.getNome() %>` escreve um valor na página.

**Onde tem `<jsp:include>`**
- `index.jsp`, `login.jsp`, `cadastro.jsp`, `integrantes.jsp`
- `area_cheff.jsp`, `area_cliente.jsp`
- `erro/login_invalido.jsp`, `erro/email_cadastrado.jsp`, `erro/erro_cadastro.jsp`

**Partes mais elaboradas**
- `area_cheff.jsp`: os cartões de **pratos** e de **pedidos** (um `for` para cada lista) e o `<script>` com a função `enviar()`, que manda PUT e DELETE com `fetch`, porque formulário HTML só envia GET e POST.
- `area_cliente.jsp`: os **checkboxes de pratos** (um `for` sobre a lista de pratos) e os cartões com os pedidos do cliente.

**Onde olhar:** `web/components/header.jsp`, `web/area_cheff.jsp` e `web/area_cliente.jsp`

---

## 7. Telas

**O que mostrar (sistema rodando)**
1. Página inicial, cadastro de cliente e login.
2. Login como **cheff**: cadastrar um prato com imagem, consultar, alterar, remover e clicar na imagem para baixar.
3. Login como **cliente**: fazer um pedido com foto da cozinha e pratos marcados, e ver em "Seus Pedidos".
4. Voltar ao **cheff**: ver o pedido novo e alterar o status.
5. Voltar ao **cliente**: ver o status atualizado.
6. Mostrar a imagem salva na pasta `uploads/`.

**Antes de apresentar**
- Banco recriado com `database/database_construct.sql`.
- Cheff criado com `database/cadastrar_cheff.sql`.
- Dados de exemplo com `database/dados_teste.sql` (opcional).
- Tomcat rodando e 2 ou 3 imagens à mão para o upload.