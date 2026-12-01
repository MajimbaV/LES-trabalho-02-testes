package br.edu.les.listatarefas.controllerTest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.web.servlet.MockMvc;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@RequiredArgsConstructor
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
public class PaginaControllerTest {

    private final MockMvc mockMvc;

    @Test
    void deveRetornarPaginaInicial() throws Exception {
        log.info("Iniciando teste da página inicial...");
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view()
                        .name("index"));

        log.info("Teste finalizado com sucesso!");
    }
}
