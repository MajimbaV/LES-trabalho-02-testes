package br.edu.les.listatarefas.ControllerTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
}
