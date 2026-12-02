package br.edu.les.listatarefas.ControllerTest;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import br.edu.les.listatarefas.modelo.Tarefa;
import br.edu.les.listatarefas.repository.TarefaRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
public class TarefaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TarefaRepository repository;

    @AfterEach
    void limparBanco() {
        repository.deleteAll();
    }

    @Test
    void deveCadastrarEConsultarTarefa() throws Exception {
        repository.deleteAll();
        String payload = """
                {
                "titulo": "Estudar testes de integração",
                "prioridade": false
                }
                """;

        log.info("Iniciando teste de cadastro de tarefa. Payload: {}", payload);

        MvcResult result = mockMvc.perform(post("/api/tarefas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.status").value("A Fazer"))
                .andReturn();

        String location = result.getResponse().getHeader("Location");
        assertNotNull(location);
        assertTrue(location.startsWith("/api/tarefas/"));
        String id = location.substring("/api/tarefas/".length());

        mockMvc.perform(get("/api/tarefas/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.titulo").value("Estudar testes de integração"))
                .andExpect(jsonPath("$.status").value("A Fazer"))
                .andExpect(jsonPath("$.prioridade").value(false));

        var persistida = repository.findById(id).orElseThrow();
        assertEquals("Estudar testes de integração", persistida.getTitulo());
        assertEquals("A Fazer", persistida.getStatus());
        assertFalse(persistida.isPrioridade());
    }

    @Test
    void devePersistirPrioridadeFinalizacaoECancelamentoPelaApi() throws Exception {
        repository.save(new Tarefa("transicao", "Validar transições", Tarefa.STATUS_A_FAZER, false, null));

        mockMvc.perform(patch("/api/tarefas/transicao/prioridade")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"prioridade\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prioridade").value(true));
        assertTrue(repository.findById("transicao").orElseThrow().isPrioridade());

        mockMvc.perform(patch("/api/tarefas/transicao/finalizar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(Tarefa.STATUS_FEITA));
        assertEquals(Tarefa.STATUS_FEITA, repository.findById("transicao").orElseThrow().getStatus());

        mockMvc.perform(patch("/api/tarefas/transicao/cancelar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(Tarefa.STATUS_CANCELADA));
        assertEquals(Tarefa.STATUS_CANCELADA, repository.findById("transicao").orElseThrow().getStatus());
    }

    @Test
    void deveRetornarErrosParaTituloVazioIdDuplicadoETarefaInexistente() throws Exception {
        mockMvc.perform(post("/api/tarefas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        repository.save(new Tarefa("duplicado", "Original", Tarefa.STATUS_A_FAZER, false, null));
        mockMvc.perform(post("/api/tarefas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":"duplicado","titulo":"Segunda tarefa"}
                                """))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/tarefas/inexistente")).andExpect(status().isNotFound());
        mockMvc.perform(patch("/api/tarefas/inexistente/cancelar")).andExpect(status().isNotFound());
    }

    @Test
    void deveCombinarFiltrosEListarSomenteFinalizadas() throws Exception {
        repository.save(new Tarefa("feita-1", "Enviar Relatório", Tarefa.STATUS_FEITA, true, null));
        repository.save(new Tarefa("feita-2", "Revisar Relatório", Tarefa.STATUS_FEITA, false, null));
        repository.save(new Tarefa("aberta-3", "Preparar Relatório", Tarefa.STATUS_A_FAZER, true, null));

        mockMvc.perform(get("/api/tarefas")
                        .param("titulo", "RELAT")
                        .param("status", Tarefa.STATUS_FEITA)
                        .param("prioridade", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value("feita-1"));

        mockMvc.perform(get("/api/tarefas/finalizadas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[*].status").value(
                        everyItem(is(Tarefa.STATUS_FEITA))));
    }
}
