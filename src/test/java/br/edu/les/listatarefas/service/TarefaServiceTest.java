package br.edu.les.listatarefas.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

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

            assertNotNull(criada.getId());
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
            Tarefa criada = service.criar(new TarefaRequest("t1", " Fazer Trabalho de Testes ", "Fazendo", true, dataLimite));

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

        @Test
        void deveLancarBadRequestQuandoTituloForEmBranco() {
            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> service.criar(new TarefaRequest(null, "   ", null, false, null)));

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
}