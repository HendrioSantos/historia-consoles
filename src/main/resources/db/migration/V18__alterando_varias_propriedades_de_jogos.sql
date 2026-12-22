ALTER TABLE jogos RENAME COLUMN tamanho_arquivo TO tamanho_arquivo_bytes;
ALTER TABLE jogos ALTER COLUMN tamanho_arquivo_bytes TYPE BIGINT USING tamanho_arquivo_bytes::BIGINT;
ALTER TABLE jogos ADD COLUMN ano_lancamento INTEGER;
ALTER TABLE jogos ADD CONSTRAINT uk_jogo_nome_ano_lancamento UNIQUE (nome, ano_lancamento);
ALTER TABLE jogos ALTER COLUMN console_id SET NOT NULL;
ALTER TABLE jogos ADD COLUMN notas_tecnicas TEXT;
ALTER TABLE jogos ADD COLUMN tipo_armazenamento VARCHAR(30);
ALTER TABLE jogos ADD CONSTRAINT chk_tipo_armazenamento
CHECK (
    tipo_armazenamento IN (
        'CIRCUITO_ANALOGICO',
        'CHIP_DEDICADO',
        'CARTUCHO_ROM',
        'FITA_CASSETE',
        'DISQUETE',
        'DISCO_OTICO',
        'DIGITAL'
    )
);

ALTER TABLE jogos ADD CONSTRAINT chk_tamanho_analogico
CHECK (
    tipo_armazenamento IS DISTINCT FROM 'CIRCUITO_ANALOGICO'
    OR tamanho_arquivo_bytes IS NULL
);
