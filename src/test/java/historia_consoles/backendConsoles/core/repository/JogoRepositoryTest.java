package historia_consoles.backendConsoles.core.repository;

import historia_consoles.backend_Consoles.aplicacao.BackendConsolesApplication;
import historia_consoles.backend_Consoles.core.models.entities.Hardware;
import historia_consoles.backend_Consoles.core.models.entities.Periodo;
import historia_consoles.backend_Consoles.core.models.entities.Console;
import historia_consoles.backend_Consoles.core.models.entities.Geracao;
import historia_consoles.backend_Consoles.core.models.entities.Jogo;
import historia_consoles.backend_Consoles.core.models.enums.*;
import historia_consoles.backend_Consoles.core.repository.ConsoleRepository;
import historia_consoles.backend_Consoles.core.repository.GeracaoRepository;
import historia_consoles.backend_Consoles.core.repository.JogoRepository;
import historia_consoles.backend_Consoles.filtradores.FiltradorSlug;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import historia_consoles.backendConsoles.PostgresIntegrationTest;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;

@DataJpaTest
@ContextConfiguration(classes = BackendConsolesApplication.class)
@AutoConfigureTestDatabase(replace = NONE)
@DisplayName("Testando a classe Jogo")
class JogoRepositoryTest extends PostgresIntegrationTest {

    @Autowired
    private JogoRepository repository;

    @Autowired
    private ConsoleRepository consoleRepository;

    @Autowired
    private GeracaoRepository geracaoRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("Mantendo as colunas e constraints do jogo alinhadas ao modelo")
    void deveManterEstruturaDoJogoAlinhadaAoModelo() {
        assertEquals("bigint", tipoColuna("tamanho_arquivo_bytes"));
        assertEquals("YES", nulabilidadeColuna("tamanho_arquivo_bytes"));
        assertEquals("integer", tipoColuna("ano_lancamento"));
        assertEquals("NO", nulabilidadeColuna("ano_lancamento"));
        assertEquals("YES", nulabilidadeColuna("notas_tecnicas"));
        assertEquals("character varying", tipoColuna("tipo_armazenamento"));
        assertEquals("YES", nulabilidadeColuna("tipo_armazenamento"));
        assertEquals("NO", nulabilidadeColuna("console_id"));

        var constraintTipo = jdbcTemplate.queryForObject(
                "select pg_get_constraintdef(oid) from pg_constraint " +
                        "where conrelid = 'jogos'::regclass and conname = 'chk_tipo_armazenamento'",
                String.class);
        for (var tipo : TipoArmazenamento.values()) {
            assertTrue(constraintTipo.contains(tipo.name()), "Constraint ausente para " + tipo.name());
        }

        var constraintTamanho = jdbcTemplate.queryForObject(
                "select pg_get_constraintdef(oid) from pg_constraint " +
                        "where conrelid = 'jogos'::regclass and conname = 'chk_tamanho_analogico'",
                String.class);
        assertTrue(constraintTamanho.contains("CIRCUITO_ANALOGICO"));
        assertTrue(constraintTamanho.contains("tamanho_arquivo_bytes"));
    }

    private String tipoColuna(String coluna) {
        return jdbcTemplate.queryForObject(
                "select data_type from information_schema.columns " +
                        "where table_schema = current_schema() and table_name = 'jogos' and column_name = ?",
                String.class,
                coluna);
    }

    private String nulabilidadeColuna(String coluna) {
        return jdbcTemplate.queryForObject(
                "select is_nullable from information_schema.columns " +
                        "where table_schema = current_schema() and table_name = 'jogos' and column_name = ?",
                String.class,
                coluna);
    }

    @Test
    @DisplayName("Criando um jogo normal com sucesso")
    void deveBuscarJogoComSucesso(){
        var geracao = Geracao.builder()
                .nome("Primeira")
                .numeroGeracao(1)
                .periodo(Periodo.builder()
                        .inicio(LocalDate.now())
                        .fim(LocalDate.now())
                        .build())
                .ativo(true)
                .atual(false)
                .slug(FiltradorSlug.gerarSlug("Primeira"))
                .fatoHistorico("Fatidico dia")
                .geracaoCronologia(GeracaoCronologia.PIONEIROS_OU_VINTAGE)
                .geracaoEmpresaDominante(GeracaoEmpresaDominante.ATARI_DOMINANTE)
                .build();
        var geracaoSalva = geracaoRepository.saveAndFlush(geracao);

        var console = Console.builder()
                .nome("console")
                .fabricante("fabricante")
                .publicadora("publi")
                .hardware(Hardware.builder().cpu("cpu").build())
                .periodo(Periodo.builder().inicio(LocalDate.now()).fim(LocalDate.now()).build())
                .geracao(geracaoSalva)
                .imagemUrl("http")
                .ativo(true)
                .slug(FiltradorSlug.gerarSlug("console"))
                .unidadesVendidas("100 milhões")
                .build();
        var consoleSalvo = consoleRepository.saveAndFlush(console);

        var jogo = Jogo.builder()
                .nome("Chrono Trigger")
                .desenvolvedora("Square")
                .publicadora("Square")
                .slug(FiltradorSlug.gerarSlug("Chrono Trigger"))
                .console(consoleSalvo)
                .jogoStatus(JogoStatus.ENTRADA_SISTEMA)
                .jogoGenero(JogoGenero.RPG)
                .imagemUrl("http://link-da-imagem-do-jogo.com")
                .urlVideo("https://youtube.com")
                .notaCritica(96)
                .jogoModo(JogoModo.MULTIPLAYER)
                .diretorCriador("Hironobu Sakaguchi")
                .midiaOriginal(JogoMidiaOriginal.CARTUCHO)
                .tamanhoArquivoBytes(4096L)
                .anoLancamento(1995)
                .notasTecnicas("Versão original")
                .tipoArmazenamento(TipoArmazenamento.CARTUCHO_ROM)
                .retrocompatibilidade(false)
                .ativo(true)
                .build();

        var jogoSalvo = repository.saveAndFlush(jogo);
        var jogobd = repository.findByIdAndAtivoTrue(jogoSalvo.getId());

        assertTrue(jogobd.isPresent());
        assertEquals(jogoSalvo, jogobd.get(), "seila");
        assertEquals("Chrono Trigger", jogobd.get().getNome());
        assertEquals(4096L, jogobd.get().getTamanhoArquivoBytes());
        assertEquals(1995, jogobd.get().getAnoLancamento());
        assertEquals("Versão original", jogobd.get().getNotasTecnicas());
        assertEquals(TipoArmazenamento.CARTUCHO_ROM, jogobd.get().getTipoArmazenamento());
    }

    @Test
    @DisplayName("Buscando jogos com um genero somente")
    void deveBuscarJogoComGeneroUnico() {
        var geracao = Geracao.builder()
                .nome("Primeira")
                .numeroGeracao(1)
                .periodo(Periodo.builder()
                        .inicio(LocalDate.now())
                        .fim(LocalDate.now())
                        .build())
                .ativo(true)
                .atual(false)
                .slug(FiltradorSlug.gerarSlug("Primeira"))
                .fatoHistorico("Fatidico dia")
                .geracaoCronologia(GeracaoCronologia.PIONEIROS_OU_VINTAGE)
                .geracaoEmpresaDominante(GeracaoEmpresaDominante.ATARI_DOMINANTE)
                .build();
        var geracaoSalva = geracaoRepository.saveAndFlush(geracao);

        var console = Console.builder()
                .nome("console")
                .fabricante("fabricante")
                .publicadora("publi")
                .hardware(Hardware.builder().cpu("cpu").build())
                .periodo(Periodo.builder().inicio(LocalDate.now()).fim(LocalDate.now()).build())
                .geracao(geracaoSalva)
                .imagemUrl("http")
                .ativo(true)
                .slug(FiltradorSlug.gerarSlug("console"))
                .unidadesVendidas("100 milhões")
                .build();
        var consoleSalvo = consoleRepository.saveAndFlush(console);

        var jogo = Jogo.builder()
                .nome("Chrono Trigger")
                .desenvolvedora("Square")
                .publicadora("Square")
                .slug(FiltradorSlug.gerarSlug("Chrono Trigger"))
                .console(consoleSalvo)
                .jogoStatus(JogoStatus.ENTRADA_SISTEMA)
                .jogoGenero(JogoGenero.RPG)
                .imagemUrl("http://link-da-imagem-do-jogo.com")
                .urlVideo("https://youtube.com")
                .notaCritica(96)
                .jogoModo(JogoModo.MULTIPLAYER)
                .diretorCriador("Hironobu Sakaguchi")
                .midiaOriginal(JogoMidiaOriginal.CARTUCHO)
                .tamanhoArquivoBytes(4096L)
                .anoLancamento(1995)
                .retrocompatibilidade(false)
                .ativo(true)
                .build();

        var jogo2 = Jogo.builder()
                .nome("Chrono Trigger2")
                .desenvolvedora("Square")
                .publicadora("Square")
                .slug(FiltradorSlug.gerarSlug("Chrono Trigger2"))
                .console(consoleSalvo)
                .jogoStatus(JogoStatus.ENTRADA_SISTEMA)
                .jogoGenero(JogoGenero.RPG)
                .imagemUrl("http://link-da-imagem-do-jogo.com")
                .urlVideo("https://youtube.com")
                .notaCritica(96)
                .jogoModo(JogoModo.SOLO)
                .diretorCriador("Hironobu Sakaguchi")
                .midiaOriginal(JogoMidiaOriginal.CARTUCHO)
                .tamanhoArquivoBytes(4096L)
                .anoLancamento(1995)
                .retrocompatibilidade(false)
                .ativo(true)
                .build();

        var jogo3 = Jogo.builder()
                .nome("Chrono Trigger3")
                .desenvolvedora("Square")
                .publicadora("Square")
                .slug(FiltradorSlug.gerarSlug("Chrono Trigger3"))
                .console(consoleSalvo)
                .jogoStatus(JogoStatus.ENTRADA_SISTEMA)
                .jogoGenero(JogoGenero.ESTRATEGIA)
                .imagemUrl("http://link-da-imagem-do-jogo.com")
                .urlVideo("https://youtube.com")
                .notaCritica(96)
                .jogoModo(JogoModo.SOLO)
                .diretorCriador("Hironobu Sakaguchi")
                .midiaOriginal(JogoMidiaOriginal.CARTUCHO)
                .tamanhoArquivoBytes(4096L)
                .anoLancamento(1995)
                .retrocompatibilidade(false)
                .ativo(true)
                .build();

        var jogoSalvo = repository.saveAndFlush(jogo);
        var jogoSalvo2 = repository.saveAndFlush(jogo2);
        var jogoSalvo3 = repository.saveAndFlush(jogo3);

        Pageable pagina = PageRequest.of(0, 10);
        Page<Jogo> paginaJogo = repository.findAllByJogoGenero(jogoSalvo.getJogoGenero(), pagina);

        var jogoBool = paginaJogo.getContent().contains(jogoSalvo);
        var jogoBool2 = paginaJogo.getContent().contains(jogoSalvo2);
        var jogoBool3 = paginaJogo.getContent().contains(jogoSalvo3);

        assertTrue(jogoBool);
        assertTrue(jogoBool2);
        assertFalse(jogoBool3);
    }

    @Test
    @DisplayName("Buscando jogo com um status somente")
    void deveBuscarJogoComStatusUnico() {
        var geracao = Geracao.builder()
                .nome("Primeira")
                .numeroGeracao(1)
                .periodo(Periodo.builder()
                        .inicio(LocalDate.now())
                        .fim(LocalDate.now())
                        .build())
                .ativo(true)
                .atual(false)
                .slug(FiltradorSlug.gerarSlug("Primeira"))
                .fatoHistorico("Fatidico dia")
                .geracaoCronologia(GeracaoCronologia.PIONEIROS_OU_VINTAGE)
                .geracaoEmpresaDominante(GeracaoEmpresaDominante.ATARI_DOMINANTE)
                .build();
        var geracaoSalva = geracaoRepository.saveAndFlush(geracao);

        var console = Console.builder()
                .nome("console")
                .fabricante("fabricante")
                .publicadora("publi")
                .hardware(Hardware.builder().cpu("cpu").build())
                .periodo(Periodo.builder().inicio(LocalDate.now()).fim(LocalDate.now()).build())
                .geracao(geracaoSalva)
                .imagemUrl("http")
                .ativo(true)
                .slug(FiltradorSlug.gerarSlug("console"))
                .unidadesVendidas("100 milhões")
                .build();
        var consoleSalvo = consoleRepository.saveAndFlush(console);

        var jogo = Jogo.builder()
                .nome("Chrono Trigger")
                .desenvolvedora("Square")
                .publicadora("Square")
                .slug(FiltradorSlug.gerarSlug("Chrono Trigger"))
                .console(consoleSalvo)
                .jogoStatus(JogoStatus.ENTRADA_SISTEMA)
                .jogoGenero(JogoGenero.RPG)
                .imagemUrl("http://link-da-imagem-do-jogo.com")
                .urlVideo("https://youtube.com")
                .notaCritica(96)
                .jogoModo(JogoModo.SOLO)
                .diretorCriador("Hironobu Sakaguchi")
                .midiaOriginal(JogoMidiaOriginal.CARTUCHO)
                .tamanhoArquivoBytes(4096L)
                .anoLancamento(1995)
                .retrocompatibilidade(false)
                .ativo(true)
                .build();

        var jogo2 = Jogo.builder()
                .nome("Chrono Trigger2")
                .desenvolvedora("Square")
                .publicadora("Square")
                .slug(FiltradorSlug.gerarSlug("Chrono Trigger2"))
                .console(consoleSalvo)
                .jogoStatus(JogoStatus.FORA_MERCADO)
                .jogoGenero(JogoGenero.RPG)
                .imagemUrl("http://link-da-imagem-do-jogo.com")
                .urlVideo("https://youtube.com")
                .notaCritica(96)
                .jogoModo(JogoModo.SOLO)
                .diretorCriador("Hironobu Sakaguchi")
                .midiaOriginal(JogoMidiaOriginal.CARTUCHO)
                .tamanhoArquivoBytes(4096L)
                .anoLancamento(1995)
                .retrocompatibilidade(false)
                .ativo(true)
                .build();

        var jogo3 = Jogo.builder()
                .nome("Chrono Trigger3")
                .desenvolvedora("Square")
                .publicadora("Square")
                .slug(FiltradorSlug.gerarSlug("Chrono Trigger3"))
                .console(consoleSalvo)
                .jogoStatus(JogoStatus.LANCADO)
                .jogoGenero(JogoGenero.ESTRATEGIA)
                .imagemUrl("http://link-da-imagem-do-jogo.com")
                .urlVideo("https://youtube.com")
                .notaCritica(96)
                .jogoModo(JogoModo.SOLO)
                .diretorCriador("Hironobu Sakaguchi")
                .midiaOriginal(JogoMidiaOriginal.CARTUCHO)
                .tamanhoArquivoBytes(4096L)
                .anoLancamento(1995)
                .retrocompatibilidade(false)
                .ativo(true)
                .build();

        var jogoSalvo = repository.saveAndFlush(jogo);
        var jogoSalvo2 = repository.saveAndFlush(jogo2);
        var jogoSalvo3 = repository.saveAndFlush(jogo3);

        Pageable pagina = PageRequest.of(0, 10);
        Page<Jogo> paginaJogo = repository.findAllByConsoleIdAndJogoStatus(consoleSalvo.getId(), JogoStatus.ENTRADA_SISTEMA, pagina);

        var jogoBool = paginaJogo.getContent().contains(jogoSalvo);
        var jogoBool2 = paginaJogo.getContent().contains(jogoSalvo2);
        var jogoBool3 = paginaJogo.getContent().contains(jogoSalvo3);

        assertTrue(jogoBool);
        assertFalse(jogoBool2);
        assertFalse(jogoBool3);
    }

    @Test
    @DisplayName("Buscando jogo com nota critica alta")
    void deveBuscarJogoComNotaCriticaAlta() {
        var geracao = Geracao.builder()
                .nome("Primeira")
                .numeroGeracao(1)
                .periodo(Periodo.builder()
                        .inicio(LocalDate.now())
                        .fim(LocalDate.now())
                        .build())
                .ativo(true)
                .atual(false)
                .slug(FiltradorSlug.gerarSlug("Primeira"))
                .fatoHistorico("Fatidico dia")
                .geracaoCronologia(GeracaoCronologia.PIONEIROS_OU_VINTAGE)
                .geracaoEmpresaDominante(GeracaoEmpresaDominante.ATARI_DOMINANTE)
                .build();
        var geracaoSalva = geracaoRepository.saveAndFlush(geracao);

        var console = Console.builder()
                .nome("console")
                .fabricante("fabricante")
                .publicadora("publi")
                .hardware(Hardware.builder().cpu("cpu").build())
                .periodo(Periodo.builder().inicio(LocalDate.now()).fim(LocalDate.now()).build())
                .geracao(geracaoSalva)
                .imagemUrl("http")
                .ativo(true)
                .slug(FiltradorSlug.gerarSlug("console"))
                .unidadesVendidas("100 milhões")
                .build();
        var consoleSalvo = consoleRepository.saveAndFlush(console);

        var jogo = Jogo.builder()
                .nome("Chrono Trigger")
                .desenvolvedora("Square")
                .publicadora("Square")
                .slug(FiltradorSlug.gerarSlug("Chrono Trigger"))
                .console(consoleSalvo)
                .jogoStatus(JogoStatus.ENTRADA_SISTEMA)
                .jogoGenero(JogoGenero.RPG)
                .imagemUrl("http://link-da-imagem-do-jogo.com")
                .urlVideo("https://youtube.com")
                .notaCritica(96)
                .jogoModo(JogoModo.SOLO)
                .diretorCriador("Hironobu Sakaguchi")
                .midiaOriginal(JogoMidiaOriginal.CARTUCHO)
                .tamanhoArquivoBytes(4096L)
                .anoLancamento(1995)
                .retrocompatibilidade(false)
                .ativo(true)
                .build();

        var jogo2 = Jogo.builder()
                .nome("Chrono Trigger2")
                .desenvolvedora("Square")
                .publicadora("Square")
                .slug(FiltradorSlug.gerarSlug("Chrono Trigger2"))
                .console(consoleSalvo)
                .jogoStatus(JogoStatus.FORA_MERCADO)
                .jogoGenero(JogoGenero.RPG)
                .imagemUrl("http://link-da-imagem-do-jogo.com")
                .urlVideo("https://youtube.com")
                .notaCritica(90)
                .jogoModo(JogoModo.SOLO)
                .diretorCriador("Hironobu Sakaguchi")
                .midiaOriginal(JogoMidiaOriginal.CARTUCHO)
                .tamanhoArquivoBytes(4096L)
                .anoLancamento(1995)
                .retrocompatibilidade(false)
                .ativo(true)
                .build();

        var jogo3 = Jogo.builder()
                .nome("Chrono Trigger3")
                .desenvolvedora("Square")
                .publicadora("Square")
                .slug(FiltradorSlug.gerarSlug("Chrono Trigger3"))
                .console(consoleSalvo)
                .jogoStatus(JogoStatus.LANCADO)
                .jogoGenero(JogoGenero.ESTRATEGIA)
                .imagemUrl("http://link-da-imagem-do-jogo.com")
                .urlVideo("https://youtube.com")
                .notaCritica(89)
                .jogoModo(JogoModo.SOLO)
                .diretorCriador("Hironobu Sakaguchi")
                .midiaOriginal(JogoMidiaOriginal.CARTUCHO)
                .tamanhoArquivoBytes(4096L)
                .anoLancamento(1995)
                .retrocompatibilidade(false)
                .ativo(true)
                .build();

        var jogoSalvo = repository.saveAndFlush(jogo);
        var jogoSalvo2 = repository.saveAndFlush(jogo2);
        var jogoSalvo3 = repository.saveAndFlush(jogo3);

        Pageable pagina = PageRequest.of(0, 10);
        Page<Jogo> paginaJogo = repository.findAllByNotaCriticaGreaterThanEqual(90, pagina);

        var jogoBool = paginaJogo.getContent().contains(jogoSalvo);
        var jogoBool2 = paginaJogo.getContent().contains(jogoSalvo2);
        var jogoBool3 = paginaJogo.getContent().contains(jogoSalvo3);

        assertTrue(jogoBool);
        assertTrue(jogoBool2);
        assertFalse(jogoBool3);
    }

    @Test
    @DisplayName("Buscando jogo com retrocompatibilidade")
    void deveBuscarJogoComRetrocompatibilidadeTrue() {
        var geracao = Geracao.builder()
                .nome("Primeira")
                .numeroGeracao(1)
                .periodo(Periodo.builder()
                        .inicio(LocalDate.now())
                        .fim(LocalDate.now())
                        .build())
                .ativo(true)
                .atual(false)
                .slug(FiltradorSlug.gerarSlug("Primeira"))
                .fatoHistorico("Fatidico dia")
                .geracaoCronologia(GeracaoCronologia.PIONEIROS_OU_VINTAGE)
                .geracaoEmpresaDominante(GeracaoEmpresaDominante.ATARI_DOMINANTE)
                .build();
        var geracaoSalva = geracaoRepository.saveAndFlush(geracao);

        var console = Console.builder()
                .nome("console")
                .fabricante("fabricante")
                .publicadora("publi")
                .hardware(Hardware.builder().cpu("cpu").build())
                .periodo(Periodo.builder().inicio(LocalDate.now()).fim(LocalDate.now()).build())
                .geracao(geracaoSalva)
                .imagemUrl("http")
                .ativo(true)
                .slug(FiltradorSlug.gerarSlug("console"))
                .unidadesVendidas("100 milhões")
                .build();
        var consoleSalvo = consoleRepository.saveAndFlush(console);

        var jogo = Jogo.builder()
                .nome("Chrono Trigger")
                .desenvolvedora("Square")
                .publicadora("Square")
                .slug(FiltradorSlug.gerarSlug("Chrono Trigger"))
                .console(consoleSalvo)
                .jogoStatus(JogoStatus.ENTRADA_SISTEMA)
                .jogoGenero(JogoGenero.RPG)
                .imagemUrl("http://link-da-imagem-do-jogo.com")
                .urlVideo("https://youtube.com")
                .notaCritica(96)
                .jogoModo(JogoModo.SOLO)
                .diretorCriador("Hironobu Sakaguchi")
                .midiaOriginal(JogoMidiaOriginal.CARTUCHO)
                .tamanhoArquivoBytes(4096L)
                .anoLancamento(1995)
                .retrocompatibilidade(true)
                .ativo(true)
                .build();

        var jogo2 = Jogo.builder()
                .nome("Chrono Trigger2")
                .desenvolvedora("Square")
                .publicadora("Square")
                .slug(FiltradorSlug.gerarSlug("Chrono Trigger2"))
                .console(consoleSalvo)
                .jogoStatus(JogoStatus.FORA_MERCADO)
                .jogoGenero(JogoGenero.RPG)
                .imagemUrl("http://link-da-imagem-do-jogo.com")
                .urlVideo("https://youtube.com")
                .notaCritica(90)
                .jogoModo(JogoModo.SOLO)
                .diretorCriador("Hironobu Sakaguchi")
                .midiaOriginal(JogoMidiaOriginal.CARTUCHO)
                .tamanhoArquivoBytes(4096L)
                .anoLancamento(1995)
                .retrocompatibilidade(false)
                .ativo(true)
                .build();

        var jogoSalvo = repository.saveAndFlush(jogo);
        var jogoSalvo2 = repository.saveAndFlush(jogo2);

        Pageable pagina = PageRequest.of(0, 10);
        Page<Jogo> paginaJogo = repository.findAllByRetrocompatibilidadeTrue(pagina);

        var jogoBool = paginaJogo.getContent().contains(jogoSalvo);
        var jogoBool2 = paginaJogo.getContent().contains(jogoSalvo2);

        assertTrue(jogoBool);
        assertFalse(jogoBool2);
    }

    @Test
    @DisplayName("Buscando genero de jogo diferente")
    void naoDeveBuscarJogoComGeneroDiferente() {
        var geracao = Geracao.builder()
                .nome("Primeira")
                .numeroGeracao(1)
                .periodo(Periodo.builder()
                        .inicio(LocalDate.now())
                        .fim(LocalDate.now())
                        .build())
                .ativo(true)
                .atual(false)
                .slug(FiltradorSlug.gerarSlug("Primeira"))
                .fatoHistorico("Fatidico dia")
                .geracaoCronologia(GeracaoCronologia.PIONEIROS_OU_VINTAGE)
                .geracaoEmpresaDominante(GeracaoEmpresaDominante.ATARI_DOMINANTE)
                .build();
        var geracaoSalva = geracaoRepository.saveAndFlush(geracao);

        var console = Console.builder()
                .nome("console")
                .fabricante("fabricante")
                .publicadora("publi")
                .hardware(Hardware.builder().cpu("cpu").build())
                .periodo(Periodo.builder().inicio(LocalDate.now()).fim(LocalDate.now()).build())
                .geracao(geracaoSalva)
                .imagemUrl("http")
                .ativo(true)
                .slug(FiltradorSlug.gerarSlug("console"))
                .unidadesVendidas("100 milhões")
                .build();
        var consoleSalvo = consoleRepository.saveAndFlush(console);

        var jogo = Jogo.builder()
                .nome("Chrono Trigger")
                .desenvolvedora("Square")
                .publicadora("Square")
                .slug(FiltradorSlug.gerarSlug("Chrono Trigger"))
                .console(consoleSalvo)
                .jogoStatus(JogoStatus.ENTRADA_SISTEMA)
                .jogoGenero(JogoGenero.RPG)
                .imagemUrl("http://link-da-imagem-do-jogo.com")
                .urlVideo("https://youtube.com")
                .notaCritica(96)
                .jogoModo(JogoModo.SOLO)
                .diretorCriador("Hironobu Sakaguchi")
                .midiaOriginal(JogoMidiaOriginal.CARTUCHO)
                .tamanhoArquivoBytes(4096L)
                .anoLancamento(1995)
                .retrocompatibilidade(true)
                .ativo(true)
                .build();

        var jogoSalvo = repository.saveAndFlush(jogo);

        Pageable pagina = PageRequest.of(0, 10);
        Page<Jogo> paginaJogo = repository.findAllByJogoGenero(JogoGenero.LUTA, pagina);

        assertEquals(0, paginaJogo.getTotalElements());
        assertFalse(paginaJogo.getContent().contains(jogoSalvo));
    }

}