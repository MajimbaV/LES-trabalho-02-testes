package br.edu.les.listatarefas.ControllerTest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@RequiredArgsConstructor
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
public class TarefaControllerTest {

    private final MockMvc mockMvc;

    @Test
    void deveCadastrarEConsultarTarefa() throws Exception {
        String payload = """
                {
                "titulo": "Estudar testes de integração"
                }
                """;

        log.info("Iniciando teste de cadastro de tarefa. Payload: {}", payload);

        MvcResult result = mockMvc.perform(post("/api/tarefas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
                .andExpect(status().isCreated())
                .andReturn();

        String resposta = result.getResponse().getContentAsString();
        log.info("Tarefa cadastrada com sucesso! Status: {} | Resposta: {}",
                result.getResponse().getStatus(), resposta);
    }
}
