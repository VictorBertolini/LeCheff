# Diagrama ER - Le Cheff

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
