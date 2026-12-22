package historia_consoles.backend_Consoles.core.dto.jogo;

import historia_consoles.backend_Consoles.core.models.entities.Jogo;
import historia_consoles.backend_Consoles.core.models.enums.JogoGenero;
import historia_consoles.backend_Consoles.core.models.enums.JogoModo;
import historia_consoles.backend_Consoles.core.models.enums.JogoStatus;
import historia_consoles.backend_Consoles.core.models.enums.TipoArmazenamento;

public record JogoListagem(
        Long id,
        String nome,
        String desenvolvedora,
        String publicadora,
        Long tamanhoArquivoBytes,
        String imagemUrl,
        String urlVideo,
        String diretorCriador,
        JogoModo jogoModo,
        JogoGenero jogoGenero,
        JogoStatus jogoStatus,
        Integer notaCritica,
        boolean retrocompatibilidade,
        Long consoleId,
        Integer anoLancamento,
        String notasTecnicas,
        TipoArmazenamento tipoArmazenamento
) {
    public JogoListagem(Jogo jogo) {
        this(
                jogo.getId(),
                jogo.getNome(),
                jogo.getDesenvolvedora(),
                jogo.getPublicadora(),
                jogo.getTamanhoArquivoBytes(),
                jogo.getImagemUrl(),
                jogo.getUrlVideo(),
                jogo.getDiretorCriador(),
                jogo.getJogoModo(),
                jogo.getJogoGenero(),
                jogo.getJogoStatus(),
                jogo.getNotaCritica(),
                jogo.isRetrocompatibilidade(),
                jogo.getConsole() != null ? jogo.getConsole().getId() : null,
                jogo.getAnoLancamento(),
                jogo.getNotasTecnicas(),
                jogo.getTipoArmazenamento()
        );
    }
}
