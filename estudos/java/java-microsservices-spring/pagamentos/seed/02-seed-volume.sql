-- 200 pagamentos gerados (MySQL 8+). Troque 200 para outro volume.
SET SESSION cte_max_recursion_depth = 100000;

INSERT INTO pagamentos (valor, nome, numero, expiracao, codigo, status, forma_de_pagamento_id, pedido_id)
WITH RECURSIVE seq (n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 200
)
SELECT
    ROUND(5 + RAND() * 2995, 2),
    CONCAT('Cliente ', LPAD(n, 4, '0')),
    ELT(1 + n % 4, '4111111111111111', '5555555555554444', '378282246310005', '6011111111111117'),
    CONCAT(2027 + n % 4, '-', LPAD(1 + n % 12, 2, '0')),
    LPAD(100 + n % 900, 3, '0'),
    ELT(1 + n % 3, 'CRIADO', 'CONFIRMADO', 'CANCELADO'),
    1 + n % 4,
    2000 + n
FROM seq;
