package historia_consoles.backend_Consoles.core.dto.jogo;

import com.fasterxml.jackson.annotation.JsonProperty;
import historia_consoles.backend_Consoles.core.models.entities.Jogo;
import historia_consoles.backend_Consoles.core.models.enums.*;
import jakarta.validation.constraints.*;

public record JogoAtualizar(
        @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres")
        String nome,
        @Size(max = 150, message = "A desenvolvedora deve ter no máximo 150 caracteres")
        String desenvolvedora,
        @Size(max = 150, message = "A publicadora deve ter no máximo 150 caracteres")
        String publicadora,
        @PositiveOrZero(message = "O tamanho do arquivo deve ser positivo ou zero")
        @JsonProperty("tamanho_arquivo_bytes")
        Long tamanhoArquivoBytes,
        @Pattern(regexp = "^(http|https)://.*$", message = "URL inválida")
        @Size(max = 255, message = "A URL da imagem deve ter no máximo 255 caracteres")
        String imagemUrl,
        @Pattern(regexp = "^https?://.*$", message = "URL do vídeo inválida")
        @Size(max = 255, message = "A URL do vídeo deve ter no máximo 255 caracteres")
        String urlVideo,
        @Size(max = 150, message = "O diretor criador deve ter no máximo 150 caracteres")
        String diretorCriador,
        JogoModo jogoModo,
        JogoGenero jogoGenero,
        JogoStatus jogoStatus,
        JogoMidiaOriginal midiaOriginal,
        @PositiveOrZero(message = "A nota deve ser positiva ou zero")
        @Max(value = 100, message = "A nota máxima permitida é 100")
        Integer notaCritica,
        Boolean ativo,
        Boolean retrocompatibilidade,
        @Min(value = 1950, message = "Ano de lançamento deve ser maior ou igual a 1950")
        @Max(value = 2100, message = "Ano de lançamento deve ser menor ou igual a 2100")
        Integer anoLancamento,
        String notasTecnicas,
        TipoArmazenamento tipoArmazenamento,
        Long consoleId
        ) {
    public JogoAtualizar(Jogo jogo) {
        this(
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
                jogo.getMidiaOriginal(),
                jogo.getNotaCritica(),
                jogo.isAtivo(),
                jogo.isRetrocompatibilidade(),
                jogo.getAnoLancamento(),
                jogo.getNotasTecnicas(),
                jogo.getTipoArmazenamento(),
                jogo.getConsole() != null ? jogo.getConsole().getId() : null
        );
    }
}
