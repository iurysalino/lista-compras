ALTER TABLE itens_lista
  ADD COLUMN unidade_medida VARCHAR(20) NOT NULL DEFAULT 'un',
  ADD COLUMN imagem_url TEXT,
  ADD COLUMN fonte_preco VARCHAR(80);
