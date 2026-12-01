#!/usr/bin/env bash
# Popula a API de pagamentos via curl. Uso: ./seed-curl.sh [BASE_URL]
BASE="${1:-http://localhost:8888}/pagamentos"

post() {
  curl -s -o /dev/null -w "%{http_code} $1\n" -X POST "$BASE" \
    -H "Content-Type: application/json" -d "$2"
}

post "Ana"   '{"valor":59.90,"nome":"Ana Souza","numero":"4111111111111111","expiracao":"2028-01","codigo":"123","status":"CRIADO","formaDePagamentoId":1,"pedidoId":1}'
post "Bruno" '{"valor":120.00,"nome":"Bruno Lima","numero":"5555555555554444","expiracao":"2027-06","codigo":"456","status":"CONFIRMADO","formaDePagamentoId":1,"pedidoId":2}'
post "Carla" '{"valor":15.50,"nome":"Carla Mendes","numero":"378282246310005","expiracao":"2029-12","codigo":"789","status":"CANCELADO","formaDePagamentoId":2,"pedidoId":3}'
post "Diego" '{"valor":999.99,"nome":"Diego Alves","numero":"6011111111111117","expiracao":"2026-12","codigo":"321","status":"CONFIRMADO","formaDePagamentoId":1,"pedidoId":4}'
post "Elisa" '{"valor":250.75,"nome":"Elisa Ramos","numero":"4012888888881881","expiracao":"2030-03","codigo":"654","status":"CRIADO","formaDePagamentoId":2,"pedidoId":5}'

# Volume: 50 pagamentos
status=(CRIADO CONFIRMADO CANCELADO)
for i in $(seq 1 50); do
  valor="$((RANDOM % 900 + 10)).$((RANDOM % 90 + 10))"
  post "lote-$i" "{\"valor\":$valor,\"nome\":\"Cliente $i\",\"numero\":\"4111111111111111\",\"expiracao\":\"2028-0$((i % 9 + 1))\",\"codigo\":\"$((100 + i))\",\"status\":\"${status[i % 3]}\",\"formaDePagamentoId\":$((i % 4 + 1)),\"pedidoId\":$((100 + i))}"
done
