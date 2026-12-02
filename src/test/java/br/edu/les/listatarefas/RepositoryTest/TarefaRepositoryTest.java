package br.edu.les.listatarefas.RepositoryTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.TestConstructor;

import br.edu.les.listatarefas.modelo.Tarefa;
import br.edu.les.listatarefas.repository.TarefaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@DataJpaTest
@RequiredArgsConstructor
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
public class TarefaRepositoryTest {

    private final TarefaRepository repository;

    @Test
    void deveRetornarSomenteTarefasFinalizadas() {
        log.info("Salvando tarefas de teste no banco H2...");
        repository.saveAll(List.of(
                new Tarefa("1", "Estudar Java", Tarefa.STATUS_FEITA, false, null),
                new Tarefa("2", "Estudar Spring", Tarefa.STATUS_A_FAZER, false, null),
                new Tarefa("3", "Revisar testes", Tarefa.STATUS_FAZENDO, false, null),
                new Tarefa("4", "Planejar revisão", Tarefa.STATUS_CANCELADA, false, null)));

        log.info("Buscando tarefas com status 'Feita'...");
        var resultado = repository.findByStatus("Feita");

        log.info("Quantidade encontrada: {} | Título: {}", resultado.size(), resultado.get(0).getTitulo());
        assertEquals(1, resultado.size());
        assertEquals("Estudar Java", resultado.get(0).getTitulo());
    }

    @Test
    void deveCombinarPesquisaParcialSemDistinguirMaiusculasComPrioridadeEPrazo() {
        LocalDate prazo = LocalDate.of(2026, 12, 10);
        repository.saveAll(List.of(
                new Tarefa("DOC-1", "Enviar Relatório", Tarefa.STATUS_A_FAZER, true, prazo),
                new Tarefa("DOC-2", "Revisar Relatório", Tarefa.STATUS_A_FAZER, false, prazo),
                new Tarefa("DOC-3", "Preparar Relatório", Tarefa.STATUS_A_FAZER, true, prazo.plusDays(1)),
                new Tarefa("EXTRA-4", "Arquivar Relatório", Tarefa.STATUS_A_FAZER, true, prazo),
                new Tarefa("DOC-5", "Enviar Planilha", Tarefa.STATUS_A_FAZER, true, prazo)));

        var resultado = repository.pesquisar("doc-", "RELAT", null, true, prazo, prazo);

        assertEquals(List.of("DOC-1"), resultado.stream().map(Tarefa::getId).toList());
    }
}
