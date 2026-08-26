CREATE TABLE supermercados (
  id UUID PRIMARY KEY,
  nome VARCHAR(160) NOT NULL,
  nome_normalizado VARCHAR(180) NOT NULL UNIQUE,
  cidade VARCHAR(100),
  estado VARCHAR(2),
  enderecos TEXT,
  criado_em TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE encartes (
  id UUID PRIMARY KEY,
  supermercado_id UUID NOT NULL REFERENCES supermercados(id) ON DELETE CASCADE,
  campanha VARCHAR(160) NOT NULL,
  data_inicio DATE NOT NULL,
  data_fim DATE NOT NULL,
  cidade VARCHAR(100),
  estado VARCHAR(2),
  arquivo_origem TEXT,
  criado_em TIMESTAMP NOT NULL DEFAULT now(),
  UNIQUE (supermercado_id, campanha, data_inicio, data_fim, arquivo_origem)
);

CREATE TABLE ofertas_encarte (
  id UUID PRIMARY KEY,
  encarte_id UUID NOT NULL REFERENCES encartes(id) ON DELETE CASCADE,
  supermercado_id UUID NOT NULL REFERENCES supermercados(id) ON DELETE CASCADE,
  produto_nome VARCHAR(180) NOT NULL,
  produto_normalizado VARCHAR(220) NOT NULL,
  marca VARCHAR(100),
  quantidade NUMERIC(10,3) NOT NULL,
  unidade_medida VARCHAR(20) NOT NULL,
  preco NUMERIC(10,2) NOT NULL,
  categoria VARCHAR(80),
  cidade VARCHAR(100),
  estado VARCHAR(2),
  imagem_url TEXT,
  arquivo_origem TEXT,
  data_inicio DATE NOT NULL,
  data_fim DATE NOT NULL,
  criado_em TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_ofertas_busca ON ofertas_encarte(supermercado_id, unidade_medida, data_inicio, data_fim);
CREATE INDEX idx_ofertas_regiao ON ofertas_encarte(categoria, data_inicio, data_fim);
CREATE INDEX idx_encartes_regiao ON encartes(cidade, estado, data_inicio, data_fim);
