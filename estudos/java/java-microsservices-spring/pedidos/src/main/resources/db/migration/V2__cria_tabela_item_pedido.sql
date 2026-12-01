CREATE TABLE item_do_pedido (
  id BIGINT NOT NULL AUTO_INCREMENT,
  descricao VARCHAR(255) DEFAULT NULL,
  quantidade INT NOT NULL,
  pedido_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  FOREIGN KEY (pedido_id) REFERENCES pedidos(id)
);
