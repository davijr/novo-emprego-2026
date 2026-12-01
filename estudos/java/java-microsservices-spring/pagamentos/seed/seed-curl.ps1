# Popula a API de pagamentos. Uso: ./seed-curl.ps1 [-Base http://localhost:8888]
param([string]$Base = "http://localhost:8888")
$url = "$Base/pagamentos"
$status = "CRIADO", "CONFIRMADO", "CANCELADO"

1..50 | ForEach-Object {
    $corpo = @{
        valor              = [math]::Round((Get-Random -Minimum 10.0 -Maximum 900.0), 2)
        nome               = "Cliente $_"
        numero             = "4111111111111111"
        expiracao          = "2028-0$($_ % 9 + 1)"
        codigo             = "$(100 + $_)"
        status             = $status[$_ % 3]
        formaDePagamentoId = $_ % 4 + 1
        pedidoId           = 100 + $_
    } | ConvertTo-Json
    $r = Invoke-WebRequest -Uri $url -Method Post -ContentType "application/json" -Body $corpo -SkipHttpErrorCheck
    "$($r.StatusCode) lote-$_"
}
