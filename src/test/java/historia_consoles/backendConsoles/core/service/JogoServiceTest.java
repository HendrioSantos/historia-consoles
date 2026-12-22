package historia_consoles.backendConsoles.core.service;

import historia_consoles.backend_Consoles.common.InvalidoException;
import historia_consoles.backend_Consoles.core.dto.jogo.JogoAtualizar;
import historia_consoles.backend_Consoles.core.dto.jogo.JogoCriar;
import historia_consoles.backend_Consoles.core.dto.jogo.JogoDetalhar;
import historia_consoles.backend_Consoles.core.exclusao.jogo.JogoMetodoExclusao;
import historia_consoles.backend_Consoles.core.models.entities.Console;
import historia_consoles.backend_Consoles.core.models.entities.Jogo;
import historia_consoles.backend_Consoles.core.models.enums.JogoGenero;
import historia_consoles.backend_Consoles.core.models.enums.JogoMidiaOriginal;
import historia_consoles.backend_Consoles.core.models.enums.JogoStatus;
import historia_consoles.backend_Consoles.core.models.enums.JogoModo;
import historia_consoles.backend_Consoles.core.models.enums.TipoArmazenamento;
import historia_consoles.backend_Consoles.core.repository.ConsoleRepository;
import historia_consoles.backend_Consoles.core.repository.JogoRepository;
import historia_consoles.backend_Consoles.validadores.ValidadorImagemUrl;
import historia_consoles.backend_Consoles.core.service.JogoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JogoServiceTest {

    @InjectMocks
    private JogoService service;
    @Mock
    private JogoRepository repository;
    @Mock
    private ConsoleRepository consoleRepository;
    @Mock
    private ValidadorImagemUrl url;
    @Mock
    private JogoMetodoExclusao jogoExclusaoMock;

    @Test
    @DisplayName("Deve criar um novo jogo com sucesso")
    void deveCriarJogoComSucesso() {
        var dto = new JogoCriar("Chrono Trigger", "Square", "Square", 4096L, JogoModo.SOLO,
                "http://imagem.com", "https://video.com", "Hironobu Sakaguchi", 1L, JogoGenero.RPG,
                JogoStatus.LANCADO, JogoMidiaOriginal.CARTUCHO, 96, 1995, "Notas técnicas",
                TipoArmazenamento.CARTUCHO_ROM);

        var consoleMock = Console.builder().id(1L).ativo(true).nome("SNES").build();
        var jogoEsperado = Jogo.builder().id(10L).nome("Chrono Trigger").console(consoleMock).build();

        when(consoleRepository.findByIdAndAtivoTrue(1L)).thenReturn(Optional.of(consoleMock));
        when(url.validarImagemUrl(any(String.class))).thenReturn("http://imagem.com");
        when(repository.save(any(Jogo.class))).thenReturn(jogoEsperado);

        var resultado = service.criar(dto);

        assertNotNull(resultado);
        assertEquals(10L, resultado.getId());
        assertEquals("Chrono Trigger", resultado.getNome());

        var jogoSalvo = ArgumentCaptor.forClass(Jogo.class);
        verify(repository).save(jogoSalvo.capture());
        assertEquals(4096L, jogoSalvo.getValue().getTamanhoArquivoBytes());
        assertEquals(1995, jogoSalvo.getValue().getAnoLancamento());
        assertEquals("Notas técnicas", jogoSalvo.getValue().getNotasTecnicas());
        assertEquals(TipoArmazenamento.CARTUCHO_ROM, jogoSalvo.getValue().getTipoArmazenamento());
    }


    @Test
    @DisplayName("Deve encontrar jogo por slug com sucesso")
    void deveBuscarJogoPorSlugComSucesso() {
        var jogo = Jogo.builder().nome("nome").slug("nome").ativo(true).build();

        when(repository.findBySlugAndAtivoTrue("nome")).thenReturn(Optional.of(jogo));

        JogoDetalhar resultado = service.encontrarJogoPorSlug("nome");

        assertNotNull(resultado);
        assertEquals("nome", resultado.nome());
    }

    @Test
    @DisplayName("Deve listar jogos por console com sucesso")
    void deveListarJogosPorConsoleComSucesso() {
        var consoleValido = Console.builder()
                .id(1L)
                .nome("Super Nintendo")
                .build();

        var jogo = Jogo.builder()
                .nome("Chrono Trigger")
                .tamanhoArquivoBytes(4096L)
                .console(consoleValido)
                .build();

        Pageable paginacao = PageRequest.of(0, 10);
        Page<Jogo> paginaMock = new PageImpl<>(List.of(jogo));

        when(repository.findAllByConsoleIdAndAtivoTrue(1L, paginacao)).thenReturn(paginaMock);

        var resultado = service.listarPorConsole(1L, paginacao);

        assertNotNull(resultado);
        assertEquals(1, resultado.getTotalElements());

        var jogoListagem = resultado.getContent().get(0);
        assertEquals("Chrono Trigger", jogoListagem.nome());
        assertEquals(4096L, jogoListagem.tamanhoArquivoBytes());
    }


    @Test
    @DisplayName("Deve encontrar jogo por id com sucesso")
    void deveBuscarJogoPorIdComSucesso() {
        var jogo = Jogo.builder().id(1L).nome("Zelda").ativo(true).build();

        when(repository.findByIdAndAtivoTrue(1L)).thenReturn(Optional.of(jogo));

        var resultado = service.encontrarJogo(1L);

        assertNotNull(resultado);
        assertEquals("Zelda", resultado.nome());
    }

    @Test
    @DisplayName("Deve retornar pagina de todos os jogos ativos com sucesso")
    void deveListarTodosOsJogosAtivosComSucesso() {
        var consoleValido = Console.builder().id(1L).nome("Super Nintendo").build();
        var jogo = Jogo.builder().nome("Chrono Trigger").console(consoleValido).build();

        Pageable paginacao = PageRequest.of(0, 10);
        Page<Jogo> paginaMock = new PageImpl<>(List.of(jogo));

        when(repository.findAllByAtivoTrue(paginacao)).thenReturn(paginaMock);

        var resultado = service.listarPaginas(paginacao);

        assertNotNull(resultado);
        assertEquals(1, resultado.getTotalElements());
        assertEquals("Chrono Trigger", resultado.getContent().get(0).nome());
    }

    @Test
    @DisplayName("Deve atualizar jogo existente com sucesso")
    void deveAtualizarJogoComSucesso() {
        var dadosAtualizar = new JogoAtualizar("nomeNovo", "dev", "publi", 4096L,
                "http://imagem.com", "https://video.com", "Diretor", JogoModo.SOLO, JogoGenero.RPG,
                JogoStatus.LANCADO, JogoMidiaOriginal.CARTUCHO, 95, true, false, 1995, "Notas atualizadas",
                TipoArmazenamento.CARTUCHO_ROM, 2L);

        var jogoAntigo = Jogo.builder().id(1L).nome("Nome Antigo").build();
        var console = Console.builder().id(2L).ativo(true).nome("SNES").build();

        when(repository.findByIdAndAtivoTrue(1L)).thenReturn(Optional.of(jogoAntigo));
        when(consoleRepository.findByIdAndAtivoTrue(2L)).thenReturn(Optional.of(console));
        when(url.validarImagemUrl("http://imagem.com")).thenReturn("http://imagem.com");
        when(repository.save(any(Jogo.class))).thenReturn(jogoAntigo);

        var resultado = service.atualizar(1L, dadosAtualizar);

        assertNotNull(resultado);
        verify(repository).save(jogoAntigo);
        assertEquals(4096L, jogoAntigo.getTamanhoArquivoBytes());
        assertEquals(1995, jogoAntigo.getAnoLancamento());
        assertEquals("Notas atualizadas", jogoAntigo.getNotasTecnicas());
        assertEquals(TipoArmazenamento.CARTUCHO_ROM, jogoAntigo.getTipoArmazenamento());
    }

    @Test
    @DisplayName("Deve processar exclusao de jogo usando a estrategia correspondente com sucesso")
    void deveProcessarExclusaoDoJogoComSucesso() {
        var listaDeEstrategias = List.of(jogoExclusaoMock);

        ReflectionTestUtils.setField(
                service, "metodoExclusao", listaDeEstrategias
        );

        when(jogoExclusaoMock.exclusaoLogica(true)).thenReturn(true);

        service.processarExclusao(1L, true);

        verify(jogoExclusaoMock).JogoExcluir(1L, repository);
    }

    @Test
    @DisplayName("Deve estourar InvalidoException quando buscar jogo por slug inexistente")
    void deveEstourarInvalidoExceptionAoBuscarSlugInexistente() {
        when(repository.findBySlugAndAtivoTrue("slug-fantasma")).thenReturn(Optional.empty());

        var excecao = assertThrows(InvalidoException.class, () -> service.encontrarJogoPorSlug("slug-fantasma"));

        assertEquals("Não foi possível encontrar o jogo pelo slug", excecao.getMessage());
    }

    @Test
    @DisplayName("Deve estourar InvalidoException quando buscar jogo por ID inexistente")
    void deveEstourarInvalidoExceptionAoBuscarIdInexistente() {
        when(repository.findByIdAndAtivoTrue(999L)).thenReturn(Optional.empty());

        var excecao = assertThrows(InvalidoException.class, () -> service.encontrarJogo(999L));

        assertEquals("Não encontrei o jogo", excecao.getMessage());
    }

    @Test
    @DisplayName("Deve estourar InvalidoException ao criar jogo com console inexistente")
    void deveEstourarInvalidoExceptionAoCriarJogoComConsoleInexistente() {
        var dto = new JogoCriar("Chrono Trigger", "Square", "Square", 4096L, JogoModo.SOLO,
                "http://imagem.com", "https://video.com", "Hironobu Sakaguchi", 999L, JogoGenero.RPG,
                JogoStatus.LANCADO, JogoMidiaOriginal.CARTUCHO, 96, 1995, null,
                TipoArmazenamento.CARTUCHO_ROM);

        when(consoleRepository.findByIdAndAtivoTrue(999L)).thenReturn(Optional.empty());

        var excecao = assertThrows(InvalidoException.class, () -> service.criar(dto));

        assertEquals("Console não encontrado", excecao.getMessage());

        verify(repository, never()).save(any(Jogo.class));
    }

    @Test
    @DisplayName("Deve rejeitar tamanho em bytes para circuito analógico na criação")
    void deveRejeitarTamanhoParaCircuitoAnalogicoAoCriar() {
        var dto = new JogoCriar("Jogo Analógico", "Dev", "Pub", 4096L, JogoModo.SOLO,
                null, null, "Diretor", 1L, JogoGenero.RPG, JogoStatus.LANCADO,
                JogoMidiaOriginal.CARTUCHO, 80, 1980, null,
                TipoArmazenamento.CIRCUITO_ANALOGICO);

        var excecao = assertThrows(InvalidoException.class, () -> service.criar(dto));

        assertEquals("Circuito analógico não pode possuir tamanho de arquivo em bytes", excecao.getMessage());
        verify(consoleRepository, never()).findByIdAndAtivoTrue(any());
        verify(repository, never()).save(any(Jogo.class));
    }

    @Test
    @DisplayName("Deve limpar tamanho ao trocar armazenamento para circuito analógico")
    void deveLimparTamanhoAoAtualizarParaCircuitoAnalogico() {
        var jogo = Jogo.builder()
                .id(1L)
                .nome("Jogo")
                .slug("jogo")
                .tamanhoArquivoBytes(4096L)
                .tipoArmazenamento(TipoArmazenamento.CARTUCHO_ROM)
                .build();
        var dto = new JogoAtualizar(null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null,
                TipoArmazenamento.CIRCUITO_ANALOGICO, null);

        when(repository.findByIdAndAtivoTrue(1L)).thenReturn(Optional.of(jogo));
        when(repository.save(jogo)).thenReturn(jogo);

        service.atualizar(1L, dto);

        assertEquals(TipoArmazenamento.CIRCUITO_ANALOGICO, jogo.getTipoArmazenamento());
        assertNull(jogo.getTamanhoArquivoBytes());
        verify(repository).save(jogo);
    }

    @Test
    @DisplayName("Deve rejeitar tamanho em bytes para circuito analógico na atualização")
    void deveRejeitarTamanhoParaCircuitoAnalogicoAoAtualizar() {
        var jogo = Jogo.builder()
                .id(1L)
                .nome("Jogo")
                .slug("jogo")
                .tipoArmazenamento(TipoArmazenamento.CARTUCHO_ROM)
                .build();
        var dto = new JogoAtualizar(null, null, null, 4096L, null, null, null, null,
                null, null, null, null, null, null, null, null,
                TipoArmazenamento.CIRCUITO_ANALOGICO, null);

        when(repository.findByIdAndAtivoTrue(1L)).thenReturn(Optional.of(jogo));

        var excecao = assertThrows(InvalidoException.class, () -> service.atualizar(1L, dto));

        assertEquals("Circuito analógico não pode possuir tamanho de arquivo em bytes", excecao.getMessage());
        verify(repository, never()).save(any(Jogo.class));
    }


    @Test
    @DisplayName("Deve estourar InvalidoException ao tentar atualizar um jogo inexistente")
    void deveEstourarInvalidoExceptionAoAtualizarJogoInexistente() {
        var dto = new JogoAtualizar("nomeNovo", "dev", "publi", 4096L,
                "http://imagem.com", "https://video.com", "Diretor", JogoModo.SOLO, JogoGenero.RPG,
                JogoStatus.LANCADO, JogoMidiaOriginal.CARTUCHO, 95, true, false, 1995, null,
                TipoArmazenamento.CARTUCHO_ROM, 2L);
        when(repository.findByIdAndAtivoTrue(999L)).thenReturn(Optional.empty());

        var excecao = assertThrows(InvalidoException.class, () -> service.atualizar(999L, dto));

        assertEquals("Jogo não encontrado", excecao.getMessage());
        verify(repository, never()).save(any(Jogo.class));
    }

    @Test
    @DisplayName("Deve estourar InvalidoException se nenhuma estrategia de exclusao de jogo for suportada")
    void deveEstourarInvalidoExceptionQuandoEstrategiaDeExclusaoNaoSuportada() {
        var listaDeEstrategias = List.of(jogoExclusaoMock);
        ReflectionTestUtils.setField(
                service, "metodoExclusao", listaDeEstrategias
        );

        when(jogoExclusaoMock.exclusaoLogica(true)).thenReturn(false);

        var excecao = assertThrows(InvalidoException.class, () -> service.processarExclusao(1L, true));

        assertEquals("Metodo de exclusão não suportado", excecao.getMessage());
    }
}