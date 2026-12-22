ALTER TABLE jogo_aud DROP COLUMN tamanho_arquivo;
ALTER TABLE jogo_aud ADD COLUMN tamanho_arquivo_bytes BIGINT;
ALTER TABLE jogo_aud ADD COLUMN ano_lancamento INTEGER;
ALTER TABLE jogo_aud ADD COLUMN notas_tecnicas TEXT;
ALTER TABLE jogo_aud ADD COLUMN tipo_armazenamento VARCHAR(30);
