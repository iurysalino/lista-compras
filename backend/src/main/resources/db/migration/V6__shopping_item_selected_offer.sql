ALTER TABLE itens_lista
  ADD COLUMN oferta_encarte_id UUID REFERENCES ofertas_encarte(id) ON DELETE SET NULL;

CREATE INDEX idx_itens_lista_oferta ON itens_lista(oferta_encarte_id);
