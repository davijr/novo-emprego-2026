-- Casos limite: validação, tamanho de colunas e formatação
INSERT INTO pagamentos (valor, nome, numero, expiracao, codigo, status, forma_de_pagamento_id, pedido_id) VALUES
(0.01,                 'Valor minimo',                   '4111111111111111',    '2028-01', '000', 'CRIADO',     1, 3001),
(99999999999999999.99, 'Valor maximo DECIMAL(19,2)',     '4111111111111111',    '2028-01', '999', 'CONFIRMADO', 1, 3002),
(0.00,                 'Valor zero',                     '4111111111111111',    '2028-01', '123', 'CANCELADO',  1, 3003),
(100.00,               REPEAT('N', 100),                 '4111111111111111',    '2028-01', '123', 'CRIADO',     1, 3004),
(100.00,               'Numero com 19 digitos',          '4111111111111111111', '2028-01', '123', 'CRIADO',     1, 3005),
(100.00,               'José da Conceição Ângelo',       '4111111111111111',    '2028-01', '123', 'CRIADO',     2, 3006),
(100.00,               'Expiracao passada',              '4111111111111111',    '2020-01', '123', 'CANCELADO',  1, 3007),
(100.00,               'Mesmo pedido A',                 '4111111111111111',    '2028-01', '123', 'CRIADO',     1, 3008),
(100.00,               'Mesmo pedido B',                 '4111111111111111',    '2028-01', '123', 'CONFIRMADO', 1, 3008);
