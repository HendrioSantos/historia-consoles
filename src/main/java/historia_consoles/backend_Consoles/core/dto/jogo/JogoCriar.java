package historia_consoles.backend_Consoles.core.dto.jogo;

import com.fasterxml.jackson.annotation.JsonProperty;
import historia_consoles.backend_Consoles.core.models.entities.Jogo;
import historia_consoles.backend_Consoles.core.models.enums.*;
import jakarta.validation.constraints.*;

public record JogoCriar(
        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres")
        String nome,
        @NotBlank(message = "Desenvolvedora é obrigatório")
        @Size(max = 150, message = "A desenvolvedora deve ter no máximo 150 caracteres")
        String desenvolvedora,
        @NotBlank(message = "Publicadora é obrigatório")
        @Size(max = 150, message = "A publicadora deve ter no máximo 150 caracteres")
        String publicadora,
        @PositiveOrZero(message = "O tamanho do arquivo deve ser positivo ou zero")
        @JsonProperty("tamanho_arquivo_bytes")
        Long tamanhoArquivoBytes,
        @NotNull(message = "Modo jogo é obrigatório")
        JogoModo jogoModo,
        @Pattern(regexp = "^(http|https)://.*$", message = "URL inválida")
        @Size(max = 255, message = "A URL da imagem deve ter no máximo 255 caracteres")
        String imagemUrl,
        @Pattern(regexp = "^https?://.*$", message = "URL do vídeo inválida")
        @Size(max = 255, message = "A URL do vídeo deve ter no máximo 255 caracteres")
        String urlVideo,
        @NotBlank(message = "Diretor criador é obrigatório")
        @Size(max = 150, message = "O diretor criador deve ter no máximo 150 caracteres")
        String diretorCriador,
        @NotNull(message = "O ID do console é obrigatório")
        Long consoleId,
        @NotNull(message = "Gênero do jogo é obrigatório")
        JogoGenero jogoGenero,
        @NotNull(message = "Status do jogo é obrigatório")
        JogoStatus jogoStatus,
        @NotNull(message = "Mídia original do jogo é obrigatória")
        JogoMidiaOriginal midiaOriginal,
        @NotNull(message = "Nota do jogo é obrigatória")
        @PositiveOrZero(message = "A nota deve ser positiva ou zero")
        @Max(value = 100, message = "A nota máxima permitida é 100")
        Integer notaCritica,
        @NotNull(message = "Ano de lançamento é obrigatório")
        @Min(value = 1950, message = "Ano de lançamento deve ser maior ou igual a 1950")
        @Max(value = 2100, message = "Ano de lançamento deve ser menor ou igual a 2100")
        Integer anoLancamento,
        String notasTecnicas,
        @NotNull(message = "Tipo de armazenamento é obrigatório")
        TipoArmazenamento tipoArmazenamento
) {
    public JogoCriar(Jogo jogo) {
        this(
                jogo.getNome(),
                jogo.getDesenvolvedora(),
                jogo.getPublicadora(),
                jogo.getTamanhoArquivoBytes(),
                jogo.getJogoModo(),
                jogo.getImagemUrl(),
                jogo.getUrlVideo(),
                jogo.getDiretorCriador(),
                jogo.getConsole() != null ? jogo.getConsole().getId() : null,
                jogo.getJogoGenero(),
                jogo.getJogoStatus(),
                jogo.getMidiaOriginal(),
                jogo.getNotaCritica(),
                jogo.getAnoLancamento(),
                jogo.getNotasTecnicas(),
                jogo.getTipoArmazenamento()
        );
    }
}
