# Apresentação - Le Cheff

| # | Parte |
|---|-------|
| 1 | Proposta |
| 2 | Banco de dados |
| 3 | Cadastro e login |
| 4 | Área do cliente |
| 5 | Cheff: pratos |
| 6 | Cheff: pedidos |

## Antes de começar

1. Recriar o banco com `database/database_construct.sql`.
2. Criar o cheff com `database/cadastrar_cheff.sql` (login: `chefchef@email.com` / senha: `123`).
3. Rodar `database/dados_teste.sql` (cliente `ana@email.com` / senha `123`, com um prato e um pedido).

---

## 1. Proposta

**Mostrar:** página inicial, Integrantes e Contato.

- O Chef Signorelli faz alta gastronomia na casa dos clientes ou em eventos.
- O sistema centraliza isso: o **cliente** escolhe os pratos e faz o pedido; o **cheff** cadastra os pratos e acompanha os pedidos.
- Mostrar a página de Integrantes e a de Contato.

---

## 2. Banco de dados

**Mostrar:** as tabelas e o diagrama no Workbench ou no IntelliJ.

- São 5 tabelas: **Cliente**, **Cheff**, **Prato**, **Pedido** e **PedidoPrato**.
- 3 relacionamentos:
  - um cliente faz vários pedidos;
  - um pedido tem vários pratos;
  - um prato pode estar em vários pedidos. A tabela **PedidoPrato** liga os dois.
- As imagens ficam na pasta `uploads/`, e o banco guarda só o nome do arquivo.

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

---

## 3. Cadastro e login

1. Cadastrar com um **email que já existe** (`ana@email.com`): aparece a página de erro.
2. Cadastrar um cliente novo: entra direto na área do cliente.
3. Clicar em **Sair** e entrar com a **senha errada**: aparece a página de erro.
4. Logar com o cliente novo.

---

## 4. Área do cliente

**Mostrar, nesta ordem:**

1. O formulário **Fazer Pedido**: data, pessoas, endereço, observações, foto da cozinha e os pratos.
2. Fazer um pedido: ele aparece em **Seus Pedidos**, com o status **Pendente** em 
   laranja.
3. Dizer que tentar outro pedido **no mesmo dia**: o sistema avisa que a data já está ocupada (o cheff faz um evento 
   por dia).
4. Clicar na foto da cozinha: a imagem é baixada.

---

## 5. Cheff: pedidos

**Na área do cheff**:

1. Mostrar os 3 painéis:
   - **Próximos:** pedidos confirmados, de hoje em diante, do mais perto para o mais longe;
   - **Pendentes:** aguardando o cheff confirmar;
   - **Realizados:** eventos que já aconteceram.
3. Mudar para **Confirmado**: o pedido vai para **Próximos**, em verde.
4. Mudar para **Realizado**: vai para **Realizados**, em azul.
5. Entrar de novo como o cliente: o status aparece atualizado, com a cor.

---

## 5. Cheff: pratos

**Entrar como cheff** (`chefchef@email.com` / `123`) e clicar em **Gerenciar Pratos**.

1. **Cadastrar** um prato
2. **Consultar** pelo número: abre a página do prato.
3. **Alterar** o nome ou a descrição: a mudança aparece no cartão.
4. Clicar na imagem do prato: ela é baixada.
5. **Remover** um prato.
6. **Remover todos**

---
