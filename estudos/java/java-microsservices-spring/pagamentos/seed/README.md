# Seeds do banco de pagamentos

Tabela `pagamentos` (MySQL, porta 3307, banco `pagamentos`, usuário/senha `pagamentos`). API em `http://localhost:8888`.

| Arquivo | Uso |
|---|---|
| [01-seed-basico.sql](01-seed-basico.sql) | 15 registros fixos cobrindo todos os status e formas de pagamento |
| [02-seed-volume.sql](02-seed-volume.sql) | 200 registros gerados (testa paginação) |
| [03-seed-casos-limite.sql](03-seed-casos-limite.sql) | Valores extremos e limites de tamanho de coluna |
| [04-seed-curl.md](04-seed-curl.md) | Seed e CRUD via API com curl (bash e PowerShell) |
| [seed-curl.sh](seed-curl.sh) | Script bash que popula via API |
| [seed-curl.ps1](seed-curl.ps1) | Script PowerShell que popula via API |
| [99-limpar.sql](99-limpar.sql) | Limpa a tabela |

## Como executar o SQL

Docker (container MySQL do docker-compose):

```bash
docker exec -i <container-mysql> mysql -upagamentos -ppagamentos pagamentos < seed/01-seed-basico.sql
```

Cliente local:

```bash
mysql -h127.0.0.1 -P3307 -upagamentos -ppagamentos pagamentos < seed/01-seed-basico.sql
```

PowerShell (não aceita `<`):

```powershell
Get-Content seed/01-seed-basico.sql -Raw | docker exec -i <container-mysql> mysql -upagamentos -ppagamentos pagamentos
```

## Convenções

- `status`: `CRIADO`, `CONFIRMADO`, `CANCELADO` (enum `StatusEnum`).
- `forma_de_pagamento_id`: 1 = crédito, 2 = débito, 3 = boleto, 4 = pix (convenção dos seeds; não há tabela).
- Cartões são números de teste públicos, não reais.
- Rode a aplicação ao menos uma vez antes, para o Flyway criar a tabela.
