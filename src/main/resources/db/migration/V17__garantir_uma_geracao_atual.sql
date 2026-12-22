UPDATE geracoes
SET atual = false
WHERE atual = true
  AND id NOT IN (
      SELECT MAX(id)
      FROM geracoes
      WHERE atual = true AND ativo = true
  )
  AND ativo = true;

CREATE UNIQUE INDEX IF NOT EXISTS ux_geracoes_uma_atual
    ON geracoes (atual)
    WHERE atual = true AND ativo = true;
