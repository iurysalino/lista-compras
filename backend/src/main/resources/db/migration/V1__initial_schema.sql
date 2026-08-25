CREATE TABLE usuarios (
  id UUID PRIMARY KEY,
  nome VARCHAR(160) NOT NULL,
  email VARCHAR(180) NOT NULL UNIQUE,
  foto_url TEXT,
  provider VARCHAR(30) NOT NULL,
  provider_id VARCHAR(180),
  onboarding_concluido BOOLEAN NOT NULL DEFAULT FALSE,
  cep VARCHAR(9),
  criado_em TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE refresh_tokens (
  id UUID PRIMARY KEY,
  usuario_id UUID NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
  token_hash VARCHAR(128) NOT NULL UNIQUE,
  expira_em TIMESTAMP NOT NULL,
  revogado BOOLEAN NOT NULL DEFAULT FALSE,
  criado_em TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE produtos (
  id UUID PRIMARY KEY,
  nome VARCHAR(160) NOT NULL,
  nome_normalizado VARCHAR(180) NOT NULL UNIQUE,
  categoria VARCHAR(80) NOT NULL
);

CREATE TABLE preco_regiao (
  id UUID PRIMARY KEY,
  produto_id UUID NOT NULL REFERENCES produtos(id) ON DELETE CASCADE,
  cep_prefixo VARCHAR(5) NOT NULL,
  preco_medio NUMERIC(10,2) NOT NULL,
  atualizado_em DATE NOT NULL,
  UNIQUE (produto_id, cep_prefixo)
);

CREATE TABLE listas_compras (
  id UUID PRIMARY KEY,
  usuario_id UUID NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
  nome VARCHAR(120) NOT NULL,
  cep VARCHAR(9),
  criada_em TIMESTAMP NOT NULL DEFAULT now(),
  atualizada_em TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE itens_lista (
  id UUID PRIMARY KEY,
  lista_id UUID NOT NULL REFERENCES listas_compras(id) ON DELETE CASCADE,
  produto_id UUID REFERENCES produtos(id),
  nome VARCHAR(160) NOT NULL,
  categoria VARCHAR(80),
  quantidade NUMERIC(10,2) NOT NULL DEFAULT 1,
  preco_estimado NUMERIC(10,2) NOT NULL DEFAULT 0,
  comprado BOOLEAN NOT NULL DEFAULT FALSE,
  criado_em TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_listas_usuario ON listas_compras(usuario_id);
CREATE INDEX idx_itens_lista ON itens_lista(lista_id);
CREATE INDEX idx_preco_regiao_prefixo ON preco_regiao(cep_prefixo);

INSERT INTO produtos (id, nome, nome_normalizado, categoria) VALUES
('11111111-1111-1111-1111-111111111111','Arroz 5kg','arroz 5kg','Mercearia'),
('22222222-2222-2222-2222-222222222222','Feijao 1kg','feijao 1kg','Mercearia'),
('33333333-3333-3333-3333-333333333333','Leite integral 1L','leite integral 1l','Laticinios'),
('44444444-4444-4444-4444-444444444444','Cafe 500g','cafe 500g','Mercearia'),
('55555555-5555-5555-5555-555555555555','Acucar 1kg','acucar 1kg','Mercearia'),
('66666666-6666-6666-6666-666666666666','Oleo de soja 900ml','oleo de soja 900ml','Mercearia'),
('77777777-7777-7777-7777-777777777777','Macarrao 500g','macarrao 500g','Mercearia'),
('88888888-8888-8888-8888-888888888888','Pao frances 1kg','pao frances 1kg','Padaria');

INSERT INTO preco_regiao (id, produto_id, cep_prefixo, preco_medio, atualizado_em) VALUES
('a1111111-1111-1111-1111-111111111111','11111111-1111-1111-1111-111111111111','690',27.90,current_date),
('a2222222-2222-2222-2222-222222222222','22222222-2222-2222-2222-222222222222','690',8.49,current_date),
('a3333333-3333-3333-3333-333333333333','33333333-3333-3333-3333-333333333333','690',6.29,current_date),
('a4444444-4444-4444-4444-444444444444','44444444-4444-4444-4444-444444444444','690',18.90,current_date),
('a5555555-5555-5555-5555-555555555555','55555555-5555-5555-5555-555555555555','690',4.99,current_date),
('a6666666-6666-6666-6666-666666666666','66666666-6666-6666-6666-666666666666','690',7.99,current_date),
('a7777777-7777-7777-7777-777777777777','77777777-7777-7777-7777-777777777777','690',4.79,current_date),
('a8888888-8888-8888-8888-888888888888','88888888-8888-8888-8888-888888888888','690',15.50,current_date);
