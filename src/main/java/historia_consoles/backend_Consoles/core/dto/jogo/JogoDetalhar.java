package historia_consoles.backend_Consoles.core.dto.jogo;

import historia_consoles.backend_Consoles.core.models.entities.Jogo;
import historia_consoles.backend_Consoles.core.models.enums.*;

public record JogoDetalhar(
        Long id,
        String nome,
        String desenvolvedora,
        String publicadora,
        Long tamanhoArquivoBytes,
        String imagemUrl,
        String urlVideo,
        String diretorCriador,
        String slug,
        JogoModo jogoModo,
        JogoGenero jogoGenero,
        JogoStatus jogoStatus,
        JogoMidiaOriginal midiaOriginal,
        Integer notaCritica,
        boolean ativo,
        boolean retrocompatibilidade,
        Long consoleId,
        Integer anoLancamento,
        String notasTecnicas,
        TipoArmazenamento tipoArmazenamento
        ) {
    public JogoDetalhar(Jogo jogo) {
        this(
                jogo.getId(),
                jogo.getNome(),
                jogo.getDesenvolvedora(),
                jogo.getPublicadora(),
                jogo.getTamanhoArquivoBytes(),
                jogo.getImagemUrl(),
                jogo.getUrlVideo(),
                jogo.getDiretorCriador(),
                jogo.getSlug(),
                jogo.getJogoModo(),
                jogo.getJogoGenero(),
                jogo.getJogoStatus(),
                jogo.getMidiaOriginal(),
                jogo.getNotaCritica(),
                jogo.isAtivo(),
                jogo.isRetrocompatibilidade(),
                jogo.getConsole() != null ? jogo.getConsole().getId() : null,
                jogo.getAnoLancamento(),
                jogo.getNotasTecnicas(),
                jogo.getTipoArmazenamento()
        );
    }
}
