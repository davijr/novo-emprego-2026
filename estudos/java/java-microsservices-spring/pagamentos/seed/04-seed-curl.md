# Seed e CRUD via API (curl)

Base: `http://localhost:8888/pagamentos`. Campos do JSON: `valor`, `nome`, `numero`, `expiracao`, `codigo`, `status`, `formaDePagamentoId`, `pedidoId`.

> **Windows PowerShell:** use `curl.exe` (o alias `curl` chama `Invoke-WebRequest`) e prefira `-d "@arquivo.json"` para evitar problemas de aspas.

## Criar

Crédito, CRIADO:

```bash
curl -i -X POST http://localhost:8888/pagamentos \
  -H "Content-Type: application/json" \
  -d '{"valor":59.90,"nome":"Ana Souza","numero":"4111111111111111","expiracao":"2028-01","codigo":"123","status":"CRIADO","formaDePagamentoId":1,"pedidoId":1}'
```

Débito, CONFIRMADO:

```bash
curl -i -X POST http://localhost:8888/pagamentos \
  -H "Content-Type: application/json" \
  -d '{"valor":120.00,"nome":"Bruno Lima","numero":"5555555555554444","expiracao":"2027-06","codigo":"456","status":"CONFIRMADO","formaDePagamentoId":2,"pedidoId":2}'
```

Boleto, CANCELADO:

```bash
curl -i -X POST http://localhost:8888/pagamentos \
  -H "Content-Type: application/json" \
  -d '{"valor":320.40,"nome":"Isabela Rocha","numero":"30569309025904","expiracao":"2028-07","codigo":"333","status":"CANCELADO","formaDePagamentoId":3,"pedidoId":3}'
```

Pix:

```bash
curl -i -X POST http://localhost:8888/pagamentos \
  -H "Content-Type: application/json" \
  -d '{"valor":45.00,"nome":"Joao Teixeira","numero":"4111111111111111","expiracao":"2027-02","codigo":"444","status":"CRIADO","formaDePagamentoId":4,"pedidoId":4}'
```

A partir de arquivo (`pagamento.json`):

```bash
curl -i -X POST http://localhost:8888/pagamentos -H "Content-Type: application/json" -d @pagamento.json
```

Lote em loop (bash):

```bash
for i in $(seq 1 20); do
  curl -s -o /dev/null -w "%{http_code}\n" -X POST http://localhost:8888/pagamentos \
    -H "Content-Type: application/json" \
    -d "{\"valor\":$((i*10)).50,\"nome\":\"Cliente $i\",\"numero\":\"4111111111111111\",\"expiracao\":\"2028-01\",\"codigo\":\"123\",\"status\":\"CRIADO\",\"formaDePagamentoId\":$((i%4+1)),\"pedidoId\":$((500+i))}"
done
```

Lote em PowerShell (arquivo temporário evita problemas de aspas):

```powershell
1..20 | ForEach-Object {
  @{valor=$_*10.5; nome="Cliente $_"; numero="4111111111111111"; expiracao="2028-01"; codigo="123"; status="CRIADO"; formaDePagamentoId=($_ % 4 + 1); pedidoId=500+$_} | ConvertTo-Json | Set-Content $env:TEMP\p.json
  curl.exe -s -o NUL -w "%{http_code}`n" -X POST http://localhost:8888/pagamentos -H "Content-Type: application/json" -d "@$env:TEMP\p.json"
}
```

## Listar (paginado)

```bash
curl -s "http://localhost:8888/pagamentos"
curl -s "http://localhost:8888/pagamentos?page=0&size=5"
curl -s "http://localhost:8888/pagamentos?page=2&size=20&sort=valor,desc"
curl -s "http://localhost:8888/pagamentos?sort=nome,asc"
```

Com `jq`:

```bash
curl -s "http://localhost:8888/pagamentos?size=50" | jq '.content[] | {id, nome, valor, status}'
curl -s "http://localhost:8888/pagamentos?size=1" | jq '.totalElements'
```

## Buscar por id

```bash
curl -s http://localhost:8888/pagamentos/1
curl -i http://localhost:8888/pagamentos/999999   # inexistente
```

## Atualizar

```bash
curl -i -X PUT http://localhost:8888/pagamentos/1 \
  -H "Content-Type: application/json" \
  -d '{"valor":79.90,"nome":"Ana Souza","numero":"4111111111111111","expiracao":"2028-01","codigo":"123","status":"CONFIRMADO","formaDePagamentoId":1,"pedidoId":1}'
```

> Atenção: em [PagamentoController.java](../src/main/java/br/com/alurafood/pagamentos/controller/PagamentoController.java) o `@PutMapping` está sem `"/{id}"`, então o PUT acima falha (404/405) até corrigir para `@PutMapping("/{id}")`.

## Excluir

```bash
curl -i -X DELETE http://localhost:8888/pagamentos/1   # 204
curl -i http://localhost:8888/pagamentos/1             # depois de excluir
```

## Casos de erro

Corpo vazio:

```bash
curl -i -X POST http://localhost:8888/pagamentos -H "Content-Type: application/json" -d '{}'
```

JSON malformado (400):

```bash
curl -i -X POST http://localhost:8888/pagamentos -H "Content-Type: application/json" -d '{"valor":'
```

Status inválido (enum, 400):

```bash
curl -i -X POST http://localhost:8888/pagamentos -H "Content-Type: application/json" \
  -d '{"valor":10,"nome":"X","numero":"4111111111111111","expiracao":"2028-01","codigo":"123","status":"INEXISTENTE","formaDePagamentoId":1,"pedidoId":1}'
```

Sem Content-Type (415):

```bash
curl -i -X POST http://localhost:8888/pagamentos -d '{"valor":10}'
```

## Scripts prontos

- Bash: `bash seed/seed-curl.sh [http://localhost:8888]`
- PowerShell: `./seed/seed-curl.ps1 -Base http://localhost:8888`
