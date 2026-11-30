# Modelo de Dados - Le Cheff

O banco tem 5 tabelas e 3 relacionamentos. O script de criação está em `database/database_construct.sql`.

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

## Cliente
| Campo    | Tipo    | Observação                |
|----------|---------|---------------------------|
| id       | inteiro | gerado pelo banco, PK     |
| nome     | String  | obrigatório               |
| idade    | inteiro | obrigatório               |
| email    | String  | obrigatório, único        |
| senha    | String  | obrigatório               |
| telefone | String  | obrigatório               |

## Cheff
| Campo | Tipo   | Observação             |
|-------|--------|------------------------|
| email | String | obrigatório, único, PK |
| senha | String | obrigatório            |

O cheff é cadastrado direto no banco, com `database/cadastrar_cheff.sql`.

## Prato
| Campo     | Tipo    | Observação                                   |
|-----------|---------|----------------------------------------------|
| id        | inteiro | gerado pelo banco, PK                        |
| nome      | String  | obrigatório                                  |
| descricao | String  | obrigatório                                  |
| categoria | String  | obrigatório (entrada, principal, sobremesa)  |
| imagem    | String  | obrigatório, nome do arquivo em `uploads/pratos` |

## Pedido
| Campo          | Tipo     | Observação                                          |
|----------------|----------|-----------------------------------------------------|
| id             | inteiro  | gerado pelo banco, PK                               |
| cliente_email  | String   | obrigatório, FK para Cliente(email)                 |
| endereco       | String   | obrigatório                                         |
| qnt_pessoas    | inteiro  | obrigatório                                         |
| data_hora      | DateTime | obrigatório, só um pedido por dia                   |
| observacoes    | String   | opcional                                            |
| status         | String   | obrigatório: Pendente (padrão), Confirmado ou Realizado |
| imagem_cozinha | String   | obrigatório, nome do arquivo em `uploads/cozinhas`  |

## PedidoPrato (quais pratos o cliente escolheu)
| Campo     | Tipo    | Observação           |
|-----------|---------|----------------------|
| pedido_id | inteiro | obrigatório, PK e FK |
| prato_id  | inteiro | obrigatório, PK e FK |

## Remoções em cascata (`ON DELETE CASCADE`)
- Apagar um **cliente** apaga os pedidos dele.
- Apagar um **pedido** apaga as linhas dele em PedidoPrato.
- Apagar um **prato** tira ele dos pedidos (apaga as linhas dele em PedidoPrato).