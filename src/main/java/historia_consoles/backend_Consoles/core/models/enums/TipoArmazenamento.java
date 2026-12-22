package historia_consoles.backend_Consoles.core.models.enums;

import lombok.Getter;

@Getter
public enum TipoArmazenamento {

    CIRCUITO_ANALOGICO("Circuito Analógico / Jumper", false),
    CHIP_DEDICADO("Chip Dedicado (Lógica Interna)", false),
    CARTUCHO_ROM("Cartucho ROM", true),
    FITA_CASSETE("Fita Cassete", true),
    DISQUETE("Disquete", true),
    DISCO_OTICO("Disco Ótico (CD/DVD/Blu-ray)", true),
    DIGITAL("Mídia Digital", true);

    private final String descricao;
    private final boolean possuiArquivoDigital;

    TipoArmazenamento(String descricao, boolean possuiArquivoDigital) {
        this.descricao = descricao;
        this.possuiArquivoDigital = possuiArquivoDigital;
    }

}
