-- 15 pagamentos fixos: todos os status e formas de pagamento
INSERT INTO pagamentos (valor, nome, numero, expiracao, codigo, status, forma_de_pagamento_id, pedido_id) VALUES
(59.90,   'Ana Souza',        '4111111111111111', '2028-01', '123', 'CRIADO',     1, 1001),
(120.00,  'Bruno Lima',       '5555555555554444', '2027-06', '456', 'CONFIRMADO', 1, 1002),
(15.50,   'Carla Mendes',     '378282246310005',  '2029-12', '789', 'CANCELADO',  2, 1003),
(999.99,  'Diego Alves',      '6011111111111117', '2026-12', '321', 'CONFIRMADO', 1, 1004),
(250.75,  'Elisa Ramos',      '4012888888881881', '2030-03', '654', 'CRIADO',     2, 1005),
(10.00,   'Fabio Costa',      '5105105105105100', '2028-09', '987', 'CONFIRMADO', 2, 1006),
(1500.00, 'Gabriela Nunes',   '4222222222222',    '2027-11', '111', 'CRIADO',     1, 1007),
(75.30,   'Hugo Pereira',     '3530111333300000', '2029-05', '222', 'CANCELADO',  1, 1008),
(320.40,  'Isabela Rocha',    '30569309025904',   '2028-07', '333', 'CONFIRMADO', 3, 1009),
(45.00,   'Joao Teixeira',    '4111111111111111', '2027-02', '444', 'CRIADO',     4, 1010),
(89.99,   'Karen Dias',       '5555555555554444', '2030-10', '555', 'CONFIRMADO', 4, 1011),
(2300.00, 'Lucas Barbosa',    '4012888888881881', '2029-08', '666', 'CRIADO',     1, 1012),
(5.00,    'Marina Freitas',   '378282246310005',  '2026-12', '777', 'CANCELADO',  2, 1013),
(670.10,  'Nicolas Araujo',   '6011111111111117', '2028-04', '888', 'CONFIRMADO', 1, 1014),
(33.33,   'Olivia Martins',   '5105105105105100', '2027-09', '999', 'CRIADO',     3, 1015);
