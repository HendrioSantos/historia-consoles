package historia_consoles.backendConsoles;

import historia_consoles.backend_Consoles.aplicacao.BackendConsolesApplication;
import historia_consoles.backend_Consoles.core.models.entities.Console;
import historia_consoles.backend_Consoles.core.models.entities.Geracao;
import historia_consoles.backend_Consoles.core.models.entities.Hardware;
import historia_consoles.backend_Consoles.core.models.entities.Jogo;
import historia_consoles.backend_Consoles.core.models.entities.Periodo;
import historia_consoles.backend_Consoles.core.models.enums.GeracaoCronologia;
import historia_consoles.backend_Consoles.core.models.enums.GeracaoEmpresaDominante;
import historia_consoles.backend_Consoles.core.models.enums.JogoGenero;
import historia_consoles.backend_Consoles.core.models.enums.JogoMidiaOriginal;
import historia_consoles.backend_Consoles.core.models.enums.JogoModo;
import historia_consoles.backend_Consoles.core.models.enums.JogoStatus;
import historia_consoles.backend_Consoles.core.models.enums.TipoArmazenamento;
import historia_consoles.backend_Consoles.core.repository.ConsoleRepository;
import historia_consoles.backend_Consoles.core.repository.GeracaoRepository;
import historia_consoles.backend_Consoles.core.repository.JogoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(classes = BackendConsolesApplication.class)
class AuditoriaIntegrationTest extends PostgresIntegrationTest {

    @Autowired
    private GeracaoRepository geracaoRepository;

    @Autowired
    private ConsoleRepository consoleRepository;

    @Autowired
    private JogoRepository jogoRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @WithMockUser(username = "auditor-teste", roles = "ADMIN")
    void devePersistirAutoriaERevisao() {
        var geracao = geracaoRepository.saveAndFlush(Geracao.builder()
                .nome("Auditoria Teste")
                .numeroGeracao(9)
                .slug("auditoria-teste")
                .fatoHistorico("Registro criado para validar auditoria")
                .geracaoCronologia(GeracaoCronologia.PIONEIROS_OU_VINTAGE)
                .geracaoEmpresaDominante(GeracaoEmpresaDominante.ATARI_DOMINANTE)
                .periodo(Periodo.builder()
                        .inicio(LocalDate.of(1970, 1, 1))
                        .fim(LocalDate.of(1975, 1, 1))
                        .build())
                .build());

        assertNotNull(geracao.getDataCriacao());
        assertEquals("auditor-teste", geracao.getCriadoPor());
        assertEquals("auditor-teste", geracao.getModificadoPor());

        var revisionUser = jdbcTemplate.queryForObject(
                "select usuario from revinfo where rev = (select max(rev) from geracao_aud where id = ?)",
                String.class,
                geracao.getId());

        assertEquals("auditor-teste", revisionUser);

        var console = consoleRepository.saveAndFlush(Console.builder()
                .nome("Console Auditoria")
                .fabricante("Fabricante")
                .publicadora("Publicadora")
                .slug("console-auditoria")
                .unidadesVendidas("1000")
                .hardware(Hardware.builder().cpu("CPU").build())
                .periodo(Periodo.builder()
                        .inicio(LocalDate.of(1970, 1, 1))
                        .fim(LocalDate.of(1975, 1, 1))
                        .build())
                .geracao(geracao)
                .build());

        var jogo = jogoRepository.saveAndFlush(Jogo.builder()
                .nome("Jogo Auditado")
                .desenvolvedora("Desenvolvedora")
                .publicadora("Publicadora")
                .tamanhoArquivoBytes(4096L)
                .jogoModo(JogoModo.SOLO)
                .diretorCriador("Diretor")
                .slug("jogo-auditado")
                .console(console)
                .jogoGenero(JogoGenero.RPG)
                .jogoStatus(JogoStatus.LANCADO)
                .midiaOriginal(JogoMidiaOriginal.CARTUCHO)
                .notaCritica(90)
                .anoLancamento(1995)
                .notasTecnicas("Dados auditados")
                .tipoArmazenamento(TipoArmazenamento.CARTUCHO_ROM)
                .build());

        var camposAuditados = jdbcTemplate.queryForMap(
                "select tamanho_arquivo_bytes, ano_lancamento, notas_tecnicas, tipo_armazenamento " +
                        "from jogo_aud where id = ? order by rev desc limit 1",
                jogo.getId());

        assertEquals(4096L, ((Number) camposAuditados.get("tamanho_arquivo_bytes")).longValue());
        assertEquals(1995, ((Number) camposAuditados.get("ano_lancamento")).intValue());
        assertEquals("Dados auditados", camposAuditados.get("notas_tecnicas"));
        assertEquals(TipoArmazenamento.CARTUCHO_ROM.name(), camposAuditados.get("tipo_armazenamento"));

        var jogoRevisionUser = jdbcTemplate.queryForObject(
                "select r.usuario from revinfo r join jogo_aud j on j.rev = r.rev " +
                        "where j.id = ? order by j.rev desc limit 1",
                String.class,
                jogo.getId());
        assertEquals("auditor-teste", jogoRevisionUser);
    }
}
