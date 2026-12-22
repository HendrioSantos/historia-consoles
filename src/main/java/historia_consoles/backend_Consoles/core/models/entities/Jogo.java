package historia_consoles.backend_Consoles.core.models.entities;

import historia_consoles.backend_Consoles.core.dto.jogo.JogoAtualizar;
import historia_consoles.backend_Consoles.core.models.EntidadeAuditavel;
import historia_consoles.backend_Consoles.core.models.enums.*;
import historia_consoles.backend_Consoles.filtradores.FiltradorSlug;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.envers.AuditTable;
import org.hibernate.envers.Audited;

@Entity
@Table(
        name = "jogos",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_jogo_nome_ano_lancamento",
                        columnNames = {"nome", "ano_lancamento"}
                )
        })
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Audited
@AuditTable(value = "jogo_aud")
public class Jogo extends EntidadeAuditavel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String desenvolvedora;

    @Column(nullable = false)
    private String publicadora;

    @Column(name = "tamanho_arquivo_bytes", nullable = true)
    private Long tamanhoArquivoBytes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "modo_jogo", columnDefinition = "TEXT")
    private JogoModo jogoModo;

    @Column(columnDefinition = "TEXT")
    private String imagemUrl;

    @Column(name = "url_video", columnDefinition = "TEXT")
    private String urlVideo;

    @Column(nullable = false, name = "diretor_criador")
    private String diretorCriador;

    @Column(nullable = false, unique = true)
    private String slug;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "console_id", nullable = false)
    private Console console;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "jogogenero")
    private JogoGenero jogoGenero;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "jogo_status")
    @Builder.Default
    private JogoStatus jogoStatus = JogoStatus.ENTRADA_SISTEMA;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "jogo_midia_original")
    private JogoMidiaOriginal midiaOriginal;

    @Column(nullable = false, name = "nota_critica")
    @PositiveOrZero(message = "Positivo ou zero")
    @Max(value = 100, message = "Nota do jogo é obrigatória")
    private Integer notaCritica;

    @Column(nullable = false, name = "ano_lancamento")
    private Integer anoLancamento;

    @Column(name = "notas_tecnicas", nullable = true, columnDefinition = "TEXT")
    private String notasTecnicas;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_armazenamento", nullable = true, length = 30)
    private TipoArmazenamento tipoArmazenamento;

    @Builder.Default
    @Column(nullable = false)
    private boolean ativo = true;

    @Builder.Default
    @Column(nullable = false)
    private boolean retrocompatibilidade = false;

//    public void atualizarJogo(JogoAtualizar dto) {
//        if (dto.nome() != null && !dto.nome().isBlank()) {
//            this.nome = dto.nome();
//            this.slug = FiltradorSlug.gerarSlug(dto.nome() + "-" + dto.anoLancamento());
//        }
//
//        if (dto.desenvolvedora() != null && !dto.desenvolvedora().isBlank()) {
//            this.desenvolvedora = dto.desenvolvedora();
//        }
//        if (dto.publicadora() != null && !dto.publicadora().isBlank()) {
//            this.publicadora = dto.publicadora();
//        }
//        if (dto.tamanhoArquivoBytes() != null) {
//            this.tamanhoArquivoBytes = dto.tamanhoArquivoBytes();
//        }
//        if (dto.urlVideo() != null && !dto.urlVideo().isBlank()) {
//            this.urlVideo = dto.urlVideo();
//        }
//        if (dto.diretorCriador() != null && !dto.diretorCriador().isBlank()) {
//            this.diretorCriador = dto.diretorCriador();
//        }
//
//        if (dto.imagemUrl() != null && !dto.imagemUrl().isBlank()) {
//            this.imagemUrl = dto.imagemUrl();
//        }
//
//        if (dto.jogoModo() != null) {
//            this.jogoModo = dto.jogoModo();
//        }
//        if (dto.jogoGenero() != null) {
//            this.jogoGenero = dto.jogoGenero();
//        }
//        if (dto.jogoStatus() != null) {
//            this.jogoStatus = dto.jogoStatus();
//        }
//        if (dto.midiaOriginal() != null) {
//            this.midiaOriginal = dto.midiaOriginal();
//        }
//        if (dto.notaCritica() != null) {
//            this.notaCritica = dto.notaCritica();
//        }
//
//        if (dto.ativo() != null) this.ativo = dto.ativo();
//        if (dto.retrocompatibilidade() != null) this.retrocompatibilidade = dto.retrocompatibilidade();
//        if (dto.anoLancamento() != null) this.anoLancamento = dto.anoLancamento();
//    }

    public void atualizarJogo(JogoAtualizar dto) {

        String novoNome = dto.nome() != null && !dto.nome().isBlank()
                ? dto.nome()
                : this.nome;

        Integer novoAno = dto.anoLancamento() != null
                ? dto.anoLancamento()
                : this.anoLancamento;

        if (dto.nome() != null && !dto.nome().isBlank()) {
            this.nome = novoNome;
        }

        if (dto.anoLancamento() != null) {
            this.anoLancamento = novoAno;
        }

        if (dto.nome() != null || dto.anoLancamento() != null) {
            this.slug = FiltradorSlug.gerarSlug(novoNome + "-" + novoAno);
        }

        if (dto.desenvolvedora() != null && !dto.desenvolvedora().isBlank()) {
            this.desenvolvedora = dto.desenvolvedora();
        }

        if (dto.publicadora() != null && !dto.publicadora().isBlank()) {
            this.publicadora = dto.publicadora();
        }

        if (dto.tamanhoArquivoBytes() != null) {
            this.tamanhoArquivoBytes = dto.tamanhoArquivoBytes();
        }

        if (dto.notasTecnicas() != null) {
            this.notasTecnicas = dto.notasTecnicas();
        }

        if (dto.tipoArmazenamento() != null) {
            this.tipoArmazenamento = dto.tipoArmazenamento();
        }

        if (dto.urlVideo() != null && !dto.urlVideo().isBlank()) {
            this.urlVideo = dto.urlVideo();
        }

        if (dto.diretorCriador() != null && !dto.diretorCriador().isBlank()) {
            this.diretorCriador = dto.diretorCriador();
        }

        if (dto.imagemUrl() != null && !dto.imagemUrl().isBlank()) {
            this.imagemUrl = dto.imagemUrl();
        }

        if (dto.jogoModo() != null) {
            this.jogoModo = dto.jogoModo();
        }

        if (dto.jogoGenero() != null) {
            this.jogoGenero = dto.jogoGenero();
        }

        if (dto.jogoStatus() != null) {
            this.jogoStatus = dto.jogoStatus();
        }

        if (dto.midiaOriginal() != null) {
            this.midiaOriginal = dto.midiaOriginal();
        }

        if (dto.notaCritica() != null) {
            this.notaCritica = dto.notaCritica();
        }

        if (dto.ativo() != null) {
            this.ativo = dto.ativo();
        }

        if (dto.retrocompatibilidade() != null) {
            this.retrocompatibilidade = dto.retrocompatibilidade();
        }
    }

    public void limparTamanhoArquivoBytes() {
        this.tamanhoArquivoBytes = null;
    }

    public void alterarConsole(Console console) {
        this.console = console;
    }

    public void alterarAtivo(boolean ativo) {

        this.ativo = ativo;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;

        if (!(obj instanceof Jogo outro)) return false;

        return id != null && id.equals(outro.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Jogo{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", desenvolvedora='" + desenvolvedora + '\'' +
                ", publicadora='" + publicadora + '\'' +
                ", anoLancamento=" + anoLancamento +
                ", ativo=" + ativo +
                '}';
    }
}
