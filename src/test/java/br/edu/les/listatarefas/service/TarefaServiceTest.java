package br.edu.les.listatarefas.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.edu.les.listatarefas.dto.PrioridadeRequest;
import br.edu.les.listatarefas.dto.TarefaRequest;
import br.edu.les.listatarefas.modelo.Tarefa;
import br.edu.les.listatarefas.repository.TarefaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class TarefaServiceTest {

    @Mock
    private TarefaRepository repository;

    @InjectMocks
    private TarefaService service;

    @Nested
    @DisplayName("RF-01: Cadastro de nova tarefa")
    class CadastroTests {

        @Test
        void deveCriarTarefaComStatusInicialAFazerESemPrioridade() {
            when(repository.existsById(anyString())).thenReturn(false);
            when(repository.save(any(Tarefa.class))).thenAnswer(inv -> inv.getArgument(0));

            Tarefa criada = service.criar(new TarefaRequest(null, "  Estudar testes  ", null, null, null));

            assertEquals(criada.getId(), UUID.fromString(criada.getId()).toString());
            assertEquals("Estudar testes", criada.getTitulo());
            assertEquals(Tarefa.STATUS_A_FAZER, criada.getStatus());
            assertFalse(criada.isPrioridade());
            assertNull(criada.getDataLimite());
            verify(repository).save(any(Tarefa.class));
        }

        @Test
        void deveCriarTarefaComValoresInformados(){
            when(repository.existsById(anyString())).thenReturn(false);
            when(repository.save(any(Tarefa.class))).thenAnswer(inv -> inv.getArgument(0));

            LocalDate dataLimite = LocalDate.of(2026, 12, 1);
            Tarefa criada = service.criar(new TarefaRequest(" t1 ", " Fazer Trabalho de Testes ", "Fazendo", true, dataLimite));

            assertEquals("t1", criada.getId());
            assertEquals("Fazer Trabalho de Testes", criada.getTitulo());
            assertEquals(Tarefa.STATUS_FAZENDO, criada.getStatus());
            assertTrue(criada.isPrioridade());
            assertEquals(dataLimite, criada.getDataLimite());
            verify(repository).save(any(Tarefa.class));
        }

        @Test
        void deveLancarConflictQuandoTarefaComIdJaUsado() {
            when(repository.existsById("t1")).thenReturn(true);

            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> service.criar(new TarefaRequest("t1", " Fazer Projeto da CLAI ", null, null, null)));

            assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
            verify(repository, never()).save(any());
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = "   ")
        void deveLancarBadRequestQuandoTituloEstiverAusente(String titulo) {
            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> service.criar(new TarefaRequest(null, titulo, null, false, null)));

            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            verify(repository, never()).save(any());
        }

        @Test
        void deveLancarBadRequestQuandoStatusInvalido() {
            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> service.criar(new TarefaRequest(null, " Criar Testes de Unidade ", "Pendente", false, null)));

            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            verify(repository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("RF-02: Assinalar Prioridade")
    class PrioridadeTests {

        @Test
        void deveMarcarTarefaComumComPrioridade(){

            Tarefa existente = new Tarefa("t1", "Criar Testes de Integração", Tarefa.STATUS_A_FAZER, false, null);
            when(repository.findById("t1")).thenReturn(Optional.of(existente));
            when(repository.save(any(Tarefa.class))).thenAnswer(inv -> inv.getArgument(0));

            Tarefa marcada = service.definirPrioridade("t1", new PrioridadeRequest(true));

            assertTrue(marcada.isPrioridade());
            verify(repository).save(existente);
        }

        @Test
        void deveManterTarefaPrioritariaComPrioridade(){
            Tarefa existente = new Tarefa("t2", "Criar Testes de Unidade", Tarefa.STATUS_A_FAZER, true, null);
            when(repository.findById("t2")).thenReturn(Optional.of(existente));
            when(repository.save(any(Tarefa.class))).thenAnswer(inv -> inv.getArgument(0));

            Tarefa marcada = service.definirPrioridade("t2", new PrioridadeRequest(true));

            assertTrue(marcada.isPrioridade());
            verify(repository).save(existente);
        }

        @Test
        void deveMarcarTarefaPrioritariaComoComum(){
            Tarefa existente = new Tarefa("t1", "Catar coquinho", Tarefa.STATUS_A_FAZER, true, null);
            when(repository.findById("t1")).thenReturn(Optional.of(existente));
            when(repository.save(any(Tarefa.class))).thenAnswer(inv -> inv.getArgument(0));

            Tarefa marcada = service.definirPrioridade("t1", new PrioridadeRequest(false));

            assertFalse(marcada.isPrioridade());
            verify(repository).save(existente);
        }

        @Test
        void deveManterTarefaComumComoComum(){
            Tarefa existente = new Tarefa("t1", "Revisar Documentação", Tarefa.STATUS_A_FAZER, false, null);
            when(repository.findById("t1")).thenReturn(Optional.of(existente));
            when(repository.save(any(Tarefa.class))).thenAnswer(inv -> inv.getArgument(0));

            Tarefa marcada = service.definirPrioridade("t1", new PrioridadeRequest(false));

            assertFalse(marcada.isPrioridade());
            verify(repository).save(existente);
        }

        @Test
        void deveLancarBadRequestQuandoPrioridadeNull(){
            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> service.definirPrioridade("t1", new PrioridadeRequest(null)));

            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            verifyNoInteractions(repository);
        }

        @Test
        void deveLancarBadRequestQuandoIdNull(){
            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> service.definirPrioridade(null, new PrioridadeRequest(true)));

            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            verifyNoInteractions(repository);
        }

        @Test
        void deveLancarBadRequestQuandoIdVazio(){
            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> service.definirPrioridade("", new PrioridadeRequest(true)));

            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            verifyNoInteractions(repository);
        }

        @Test
        void deveLancarNotFoundQuandoTarefaInexistente(){
            when(repository.findById("t1")).thenReturn(Optional.empty());
            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> service.definirPrioridade("t1", new PrioridadeRequest(true)));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(repository, never()).save(any());
        }

    }

    @Nested
    @DisplayName("RF-03: Cancelar tarefa existente")
    class CancelarTests {

        @ParameterizedTest(name = "Deve alterar status de {0} para Cancelada")
        @ValueSource(strings = {
                Tarefa.STATUS_A_FAZER,
                Tarefa.STATUS_FAZENDO,
                Tarefa.STATUS_FEITA,
                Tarefa.STATUS_CANCELADA
        })
        void deveAlterarStatusParaCancelada(String statusInicial) {
            Tarefa existente = new Tarefa("t1", "Revisar PR", statusInicial, false, null);
            when(repository.findById("t1")).thenReturn(Optional.of(existente));
            when(repository.save(any(Tarefa.class))).thenAnswer(inv -> inv.getArgument(0));

            Tarefa cancelada = service.cancelar("t1");

            assertEquals(Tarefa.STATUS_CANCELADA, cancelada.getStatus());
            verify(repository).save(existente);
        }

        @Test
        void deveManterStatusCancelada(){
            Tarefa existente = new Tarefa("t1", "Subir PR", Tarefa.STATUS_CANCELADA, false, null);
            when(repository.findById("t1")).thenReturn(Optional.of(existente));
            when(repository.save(any(Tarefa.class))).thenAnswer(inv -> inv.getArgument(0));

            Tarefa cancelada = service.cancelar("t1");

            assertEquals(Tarefa.STATUS_CANCELADA, cancelada.getStatus());
            verify(repository).save(existente);
        }

        @Test
        void deveLancarNotFoundQuandoTarefaInexistente(){
            when(repository.findById("t1")).thenReturn(Optional.empty());
            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> service.cancelar("t1"));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(repository, never()).save(any());
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"     "})
        void deveLancarBadRequestQuandoIdVazio(String id){
            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> service.cancelar(""));

            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            verifyNoInteractions(repository);
        }

    }

    @Nested
    @DisplayName("RF-04 - Finalizar Tarefa")
    class FinalizarTests {

        @ParameterizedTest(name = "Deve alterar status de {0} para Feita")
        @ValueSource(strings = {
                Tarefa.STATUS_A_FAZER,
                Tarefa.STATUS_FAZENDO,
                Tarefa.STATUS_FEITA,
                Tarefa.STATUS_CANCELADA
        })
        void deveAlterarStatusParaFeita(String statusInicial) {
            Tarefa existente = new Tarefa("t1", "Criar Repo", statusInicial, false, null);
            when(repository.findById("t1")).thenReturn(Optional.of(existente));
            when(repository.save(any(Tarefa.class))).thenAnswer(inv -> inv.getArgument(0));

            Tarefa finalizada = service.finalizar("t1");

            assertEquals(Tarefa.STATUS_FEITA, finalizada.getStatus());
            verify(repository).save(existente);
        }

        @Test
        void deveLancarNotFoundQuandoTarefaInexistente(){
            when(repository.findById("t1")).thenReturn(Optional.empty());
            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> service.finalizar("t1"));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(repository, never()).save(any());
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = "     ")
        void deveLancarBadRequestQuandoIdInvalido(String id){
            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> service.finalizar(id));

            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            verifyNoInteractions(repository);
        }

    }

    @Nested
    @DisplayName("RF05 - Listar Tarefas Existentes")
    class ListarExistentesTests {

        @Test
        void deveRetornarListaQuandoTarefasExistentes(){
            Tarefa tarefaA = new Tarefa("t1", "Estudar BD2", Tarefa.STATUS_FEITA, false, null);
            Tarefa tarefaB = new Tarefa("t2", "Estudar Laboratório de ESW", Tarefa.STATUS_FEITA, false, null);
            Tarefa tarefaC = new Tarefa("t3", "Estudar Laboratório de Redes", Tarefa.STATUS_A_FAZER, false, null);

            List<Tarefa> listaEsperada = List.of(tarefaA, tarefaB, tarefaC);
            when(repository.pesquisar(null, null, null, null, null, null ))
                    .thenReturn(listaEsperada);

            List<Tarefa> listaRecebida = service.listar(null, null, null, null, null, null);

            assertEquals(3, listaRecebida.size());
            assertEquals(listaEsperada, listaRecebida);
            verify(repository).pesquisar(null, null, null, null, null, null);
        }

        @Test
        void deveRetornarListaVaziaQuandoTarefasInexistentes(){
            List<Tarefa> listaEsperada = List.of();
            when(repository.pesquisar(null, null, null, null, null, null ))
                    .thenReturn(listaEsperada);

            List<Tarefa> listaRecebida = service.listar(null, null, null, null, null, null);

            assertEquals(0, listaRecebida.size());
            assertTrue(listaRecebida.isEmpty());
            assertEquals(listaEsperada, listaRecebida);
            verify(repository).pesquisar(null, null, null, null, null, null);
        }

        @Test
        void deveRetornarTarefaQuandoBuscaComIdExistente(){
            String id = "t1";
            Tarefa tarefaEsperada = new Tarefa(id, "Integrar o Login", Tarefa.STATUS_FEITA, false, null);
            when(repository.findById(id)).thenReturn(Optional.of(tarefaEsperada));

            Tarefa tarefaRecebida = service.buscar(id);

            assertEquals(tarefaEsperada, tarefaRecebida);
            verify(repository).findById(id);
        }

        @Test
        void deveLancarNotFoundQuandoBuscaComIdInexistente(){
            String id = "t1";
            when(repository.findById(id)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> service.buscar(id));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(repository).findById(id);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"    "})
        void deveLancarBadRequestQuandoBuscaComIdInvalido(String id){
            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> service.buscar(id));

            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            verifyNoInteractions(repository);
        }
    }

    @Nested
    @DisplayName("RF06 - Listar Tarefas Finalizadas")
    class ListarFinalizadasTests{

        @Test
        void deveRetornarListaDeTarefasFinalizadas(){
            Tarefa tarefaA = new Tarefa("t1", "Estudar BD2", Tarefa.STATUS_FEITA, false, null);
            Tarefa tarefaB = new Tarefa("t2", "Estudar Laboratório de ESW", Tarefa.STATUS_FEITA, false, null);
            Tarefa tarefaC = new Tarefa("t3", "Estudar POO", Tarefa.STATUS_FEITA, false, null);

            List<Tarefa> listaEsperada = List.of(tarefaA, tarefaB, tarefaC);
            when(repository.findByStatus(Tarefa.STATUS_FEITA)).thenReturn(listaEsperada);

            List<Tarefa> listaRecebida = service.listarFinalizadas();

            assertEquals(3, listaRecebida.size());
            assertEquals(listaEsperada, listaRecebida);
            verify(repository).findByStatus(Tarefa.STATUS_FEITA);
        }

        @Test
        void deveRetornarListaVaziaQuandoSemTarefasFinalizadas(){
            List<Tarefa> listaEsperada = List.of();
            when(repository.findByStatus(Tarefa.STATUS_FEITA)).thenReturn(listaEsperada);

            List<Tarefa> listaRecebida = service.listarFinalizadas();

            assertTrue(listaRecebida.isEmpty());
            assertEquals(listaEsperada, listaRecebida);
            verify(repository).findByStatus(Tarefa.STATUS_FEITA);
        }
    }

    @Nested
    @DisplayName("RF07 - Pesquisar por Atributos")
    class PesquisaAtributosTests{

        @Test
        void deveRetornarListaComIdCorrespondente(){
            String idQuery = "tarefa";

            Tarefa tarefaA = new Tarefa("tarefa-01", "Estudar BD2", Tarefa.STATUS_FEITA, false, null);
            Tarefa tarefaC = new Tarefa("tarefa-03", "Estudar POO", Tarefa.STATUS_FEITA, false, null);

            List<Tarefa> listaEsperada = List.of(tarefaA, tarefaC);
            when(repository.pesquisar(idQuery, null, null, null, null, null))
                    .thenReturn(listaEsperada);

            List<Tarefa> listaRecebida = service.listar(idQuery, null, null, null, null, null);

            assertEquals(2, listaRecebida.size());
            assertEquals(listaEsperada, listaRecebida);
            verify(repository).pesquisar(idQuery, null, null, null, null, null);
        }

        @Test
        void deveTratarIdComEspacos(){
            String idQuery = "tarefa";
            String idQueryComEspacos = "    tarefa        ";

            Tarefa tarefaA = new Tarefa("tarefa-01", "Estudar BD2", Tarefa.STATUS_FEITA, false, null);
            Tarefa tarefaC = new Tarefa("tarefa-03", "Estudar POO", Tarefa.STATUS_FEITA, false, null);

            List<Tarefa> listaEsperada = List.of(tarefaA, tarefaC);
            when(repository.pesquisar(idQuery, null, null, null, null, null))
                    .thenReturn(listaEsperada);

            List<Tarefa> listaRecebida = service.listar(idQueryComEspacos, null, null, null, null, null);

            assertEquals(2, listaRecebida.size());
            assertEquals(listaEsperada, listaRecebida);
            verify(repository).pesquisar(idQuery, null, null, null, null, null);
        }


        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"  "})
        void deveIgnorarIdVazioOuNulo(String idQuery){
            Tarefa tarefaA = new Tarefa("tarefa-01", "Estudar BD2", Tarefa.STATUS_FEITA, false, null);
            Tarefa tarefaB = new Tarefa("task-02", "Estudar LES", Tarefa.STATUS_FEITA, false, null);
            Tarefa tarefaC = new Tarefa("t3", "Estudar POO", Tarefa.STATUS_FEITA, false, null);

            List<Tarefa> listaEsperada = List.of(tarefaA, tarefaB, tarefaC);
            when(repository.pesquisar(null, null, null, null, null, null))
                    .thenReturn(listaEsperada);

            List<Tarefa> listaRecebida = service.listar(idQuery, null, null, null, null, null);

            assertEquals(3, listaRecebida.size());
            assertEquals(listaEsperada, listaRecebida);
            verify(repository).pesquisar(null, null, null, null, null, null);
        }

        @Test
        void deveRetornarListaComTituloCorrespondente(){
            String tituloQuery = "Estudar";

            Tarefa tarefaA = new Tarefa("t1", "Estudar BD2", Tarefa.STATUS_FEITA, false, null);
            Tarefa tarefaC = new Tarefa("t3", "Estudar POO", Tarefa.STATUS_FEITA, false, null);

            List<Tarefa> listaEsperada = List.of(tarefaA, tarefaC);
            when(repository.pesquisar(null, tituloQuery, null, null, null, null))
                    .thenReturn(listaEsperada);

            List<Tarefa> listaRecebida = service.listar(null, tituloQuery, null, null, null, null);

            assertEquals(2, listaRecebida.size());
            assertEquals(listaEsperada, listaRecebida);
            verify(repository).pesquisar(null, tituloQuery, null, null, null, null);
        }

        @Test
        void deveTratarTituloComEspacos(){
            String tituloQuery = "Estudar";
            String tituloQueryComEspacos = "    Estudar        ";

            Tarefa tarefaA = new Tarefa("tarefa-01", "Estudar BD2", Tarefa.STATUS_FEITA, false, null);
            Tarefa tarefaC = new Tarefa("tarefa-03", "Estudar POO", Tarefa.STATUS_FEITA, false, null);

            List<Tarefa> listaEsperada = List.of(tarefaA, tarefaC);
            when(repository.pesquisar(null, tituloQuery, null, null, null, null))
                    .thenReturn(listaEsperada);

            List<Tarefa> listaRecebida = service.listar(null, tituloQueryComEspacos, null, null, null, null);

            assertEquals(2, listaRecebida.size());
            assertEquals(listaEsperada, listaRecebida);
            verify(repository).pesquisar(null, tituloQuery, null, null, null, null);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"  "})
        void deveIgnorarTituloVazioOuNulo(String tituloQuery){
            Tarefa tarefaA = new Tarefa("tarefa-01", "Estudar BD2", Tarefa.STATUS_FEITA, false, null);
            Tarefa tarefaB = new Tarefa("task-02", "Estudar LES", Tarefa.STATUS_FEITA, false, null);
            Tarefa tarefaC = new Tarefa("t3", "Estudar POO", Tarefa.STATUS_FEITA, false, null);

            List<Tarefa> listaEsperada = List.of(tarefaA, tarefaB, tarefaC);
            when(repository.pesquisar(null, null, null, null, null, null))
                    .thenReturn(listaEsperada);

            List<Tarefa> listaRecebida = service.listar(null, tituloQuery, null, null, null, null);

            assertEquals(3, listaRecebida.size());
            assertEquals(listaEsperada, listaRecebida);
            verify(repository).pesquisar(null, null, null, null, null, null);
        }

        @ParameterizedTest
        @ValueSource(strings = {
                Tarefa.STATUS_A_FAZER,
                Tarefa.STATUS_FAZENDO,
                Tarefa.STATUS_FEITA,
                Tarefa.STATUS_CANCELADA
        })
        void deveRetornarListaComStatusCorrespondente(String statusQuery){
            Tarefa tarefaA = new Tarefa("t1", "Estudar BD2", statusQuery, false, null);
            Tarefa tarefaB = new Tarefa("t2", "Estudar POO", statusQuery, false, null);

            List<Tarefa> listaEsperada = List.of(tarefaA, tarefaB);
            when(repository.pesquisar(null, null, statusQuery, null, null, null))
                    .thenReturn(listaEsperada);

            List<Tarefa> listaRecebida = service.listar(null, null, statusQuery, null, null, null);

            assertEquals(2, listaRecebida.size());
            assertEquals(listaEsperada, listaRecebida);
            verify(repository).pesquisar(null, null, statusQuery, null, null, null);

        }
        @ParameterizedTest
        @ValueSource(strings = {
                "A Fazer",
                "Fazendo",
                "Feita",
                "Cancelada"
        })
        void deveRetornarListaComStatusEmTextoCorrespondente(String statusQuery){
            Tarefa tarefaA = new Tarefa("t1", "Estudar BD2", statusQuery, false, null);
            Tarefa tarefaB = new Tarefa("t2", "Estudar POO", statusQuery, false, null);

            List<Tarefa> listaEsperada = List.of(tarefaA, tarefaB);
            when(repository.pesquisar(null, null, statusQuery, null, null, null))
                    .thenReturn(listaEsperada);

            List<Tarefa> listaRecebida = service.listar(null, null, statusQuery, null, null, null);

            assertEquals(2, listaRecebida.size());
            assertEquals(listaEsperada, listaRecebida);
            verify(repository).pesquisar(null, null, statusQuery, null, null, null);
        }

        @ParameterizedTest
        @NullAndEmptySource
        void deveIgnorarStatusNuloOuVazio(String statusQuery){
            Tarefa tarefaA = new Tarefa("t1", "Estudar BD2", Tarefa.STATUS_A_FAZER, true, null);
            Tarefa tarefaB = new Tarefa("t2", "Estudar LES", Tarefa.STATUS_FAZENDO, false, null);
            Tarefa tarefaC = new Tarefa("t3", "Estudar POO", Tarefa.STATUS_FEITA, false, null);
            Tarefa tarefaD = new Tarefa("t4", "Estudar LRC", Tarefa.STATUS_CANCELADA, false, null);

            List<Tarefa> listaEsperada = List.of(tarefaA, tarefaB, tarefaC, tarefaD);
            when(repository.pesquisar(null, null, statusQuery, null, null, null))
                    .thenReturn(listaEsperada);

            List<Tarefa> listaRecebida = service.listar(null, null, statusQuery, null, null, null);

            assertEquals(4, listaRecebida.size());
            assertEquals(listaEsperada, listaRecebida);
            verify(repository).pesquisar(null, null, statusQuery, null, null, null);
        }

        @ParameterizedTest
        @ValueSource(strings = { "Texto Qualquer" })
        void deveLancarBadRequestQuandoStatusInvalido(String statusQuery){
            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> service.listar(null, null, statusQuery, null, null, null));

            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            verifyNoInteractions(repository);
        }

        @ParameterizedTest
        @ValueSource(booleans = {
                true,
                false
        })
        void deveRetornarListaComPrioridadeCorrespondente(boolean prioridadeQuery){
            Tarefa tarefaA = new Tarefa("t1", "Estudar BD2", Tarefa.STATUS_A_FAZER, prioridadeQuery, null);
            Tarefa tarefaB = new Tarefa("t2", "Estudar POO", Tarefa.STATUS_FAZENDO, prioridadeQuery, null);

            List<Tarefa> listaEsperada = List.of(tarefaA, tarefaB);
            when(repository.pesquisar(null, null, null, prioridadeQuery, null, null))
                    .thenReturn(listaEsperada);

            List<Tarefa> listaRecebida = service.listar(null, null, null, prioridadeQuery, null, null);

            assertEquals(2, listaRecebida.size());
            assertEquals(listaEsperada, listaRecebida);
            verify(repository).pesquisar(null, null, null, prioridadeQuery, null, null);
        }

        @Test
        void deveIgnorarPrioridadeNull(){
            Tarefa tarefaA = new Tarefa("t1", "Estudar BD2", Tarefa.STATUS_A_FAZER, true, null);
            Tarefa tarefaB = new Tarefa("t2", "Estudar POO", Tarefa.STATUS_FAZENDO, false, null);

            List<Tarefa> listaEsperada = List.of(tarefaA, tarefaB);
            when(repository.pesquisar(null, null, null, null, null, null))
                    .thenReturn(listaEsperada);

            List<Tarefa> listaRecebida = service.listar(null, null, null, null, null, null);

            assertEquals(2, listaRecebida.size());
            assertEquals(listaEsperada, listaRecebida);
            verify(repository).pesquisar(null, null, null, null, null, null);
        }

        @Test
        void deveRetornarListaComDataLimiteDe(){
            LocalDate dataLimiteA = LocalDate.of(2026, 12, 1);
            LocalDate dataLimiteB = LocalDate.of(2026, 12, 5);
            LocalDate dataLimiteDeQuery = LocalDate.of(2026, 11, 30);

            Tarefa tarefaA = new Tarefa("t1", "Estudar BD2", Tarefa.STATUS_A_FAZER, false, dataLimiteA);
            Tarefa tarefaB = new Tarefa("t2", "Estudar POO", Tarefa.STATUS_FAZENDO, false, dataLimiteB);

            List<Tarefa> listaEsperada = List.of(tarefaA, tarefaB);
            when(repository.pesquisar(null, null, null, null, dataLimiteDeQuery, null))
                    .thenReturn(listaEsperada);

            List<Tarefa> listaRecebida = service.listar(null, null, null, null, dataLimiteDeQuery, null);

            assertEquals(2, listaRecebida.size());
            assertEquals(listaEsperada, listaRecebida);
            verify(repository).pesquisar(null, null, null, null, dataLimiteDeQuery, null);
        }


        @Test
        void deveRetornarListaComDataLimiteAte(){
            LocalDate dataLimiteA = LocalDate.of(2026, 12, 1);
            LocalDate dataLimiteB = LocalDate.of(2026, 12, 3);
            LocalDate dataLimiteAteQuery = LocalDate.of(2026, 12, 4);

            Tarefa tarefaA = new Tarefa("t1", "Estudar BD2", Tarefa.STATUS_A_FAZER, false, dataLimiteA);
            Tarefa tarefaB = new Tarefa("t2", "Estudar POO", Tarefa.STATUS_FAZENDO, false, dataLimiteB);

            List<Tarefa> listaEsperada = List.of(tarefaA, tarefaB);
            when(repository.pesquisar(null, null, null, null, null, dataLimiteAteQuery))
                    .thenReturn(listaEsperada);

            List<Tarefa> listaRecebida = service.listar(null, null, null, null, null, dataLimiteAteQuery);

            assertEquals(2, listaRecebida.size());
            assertEquals(listaEsperada, listaRecebida);
            verify(repository).pesquisar(null, null, null, null, null, dataLimiteAteQuery);
        }

        @Test
        void deveIgnorarDataLimiteNull(){
            LocalDate dataLimiteA = LocalDate.of(2026, 11, 30);
            LocalDate dataLimiteB = LocalDate.of(2026, 12, 4);

            Tarefa tarefaA = new Tarefa("t1", "Estudar BD2", Tarefa.STATUS_A_FAZER, true, dataLimiteA);
            Tarefa tarefaB = new Tarefa("t2", "Estudar POO", Tarefa.STATUS_FAZENDO, false, dataLimiteB);

            List<Tarefa> listaEsperada = List.of(tarefaA, tarefaB);
            when(repository.pesquisar(null, null, null, null, null, null))
                    .thenReturn(listaEsperada);

            List<Tarefa> listaRecebida = service.listar(null, null, null, null, null, null);

            assertEquals(2, listaRecebida.size());
            assertEquals(listaEsperada, listaRecebida);
            verify(repository).pesquisar(null, null, null, null, null, null);
        }

        @Test
        void deveLancarBadRequestQuandoDataAteAntesDataDe(){
            LocalDate dataLimiteDe = LocalDate.of(2026, 12, 4);
            LocalDate dataLimiteAte = LocalDate.of(2026, 11, 30);

            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> service.listar(null, null, null, null, dataLimiteDe, dataLimiteAte));

            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            verifyNoInteractions(repository);
        }

        @Test
        void deveRetornarListaComFiltrosCorrespondentes(){
            String idQuery = "tarefa";
            String tituloQuery = "Sprint";
            String statusQuery = Tarefa.STATUS_A_FAZER;
            boolean prioridadeQuery = true;
            LocalDate dataLimiteDeQuery = LocalDate.of(2026, 11, 30);
            LocalDate dataLimiteAteQuery = LocalDate.of(2026, 12, 4);

            Tarefa tarefa = new Tarefa(
                    "tarefa-01",
                    "Entrega da Sprint 3 do Projeto da Clai",
                    Tarefa.STATUS_A_FAZER,
                    true,
                    LocalDate.of(2026, 12, 2)
            );

            List<Tarefa> listaEsperada = List.of(tarefa);
            when(repository.pesquisar(idQuery, tituloQuery, statusQuery, prioridadeQuery, dataLimiteDeQuery, dataLimiteAteQuery))
                    .thenReturn(listaEsperada);

            List<Tarefa> listaRecebida = service.listar(idQuery, tituloQuery, statusQuery, prioridadeQuery, dataLimiteDeQuery, dataLimiteAteQuery);

            assertEquals(1, listaRecebida.size());
            assertEquals(listaEsperada, listaRecebida);
            verify(repository).pesquisar(idQuery, tituloQuery, statusQuery, prioridadeQuery, dataLimiteDeQuery, dataLimiteAteQuery);
        }

    }
}