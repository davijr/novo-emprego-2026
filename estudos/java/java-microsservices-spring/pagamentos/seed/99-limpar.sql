-- Remove todos os dados e reinicia o AUTO_INCREMENT
TRUNCATE TABLE pagamentos;

-- Alternativa preservando o contador:
-- DELETE FROM pagamentos;

-- Remover só os seeds por faixa de pedido:
-- DELETE FROM pagamentos WHERE pedido_id BETWEEN 1001 AND 1015;
-- DELETE FROM pagamentos WHERE pedido_id BETWEEN 2001 AND 2200;
-- DELETE FROM pagamentos WHERE pedido_id BETWEEN 3001 AND 3008;
