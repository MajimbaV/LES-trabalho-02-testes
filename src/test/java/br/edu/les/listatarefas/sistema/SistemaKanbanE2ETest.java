package br.edu.les.listatarefas.sistema;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.les.listatarefas.repository.TarefaRepository;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SistemaKanbanE2ETest {

    @LocalServerPort
    private int port;

    @Autowired
    private TarefaRepository repository;

    private static Playwright playwright;
    private static Browser browser;
    private Page page;

    @BeforeAll
    static void iniciarNavegador() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
    }

    @AfterAll
    static void fecharNavegador() {
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }

    @BeforeEach
    void prepararCenario() {
        repository.deleteAll();
        page = browser.newPage();
        page.navigate("http://localhost:" + port + "/");
    }

    @AfterEach
    void fecharPagina() {
        if (page != null) {
            page.close();
        }
        repository.deleteAll();
    }

    @Test
    void st01_deveCadastrarEManterTarefaAposRecarregar() {
        String titulo = "ST-01 tarefa persistente";
        page.locator("#nova-tarefa-titulo").fill(titulo);
        page.locator("#btn-adicionar").click();

        Locator cartao = localizarCartao("#col-a-fazer", titulo);
        cartao.waitFor();
        assertTrue(cartao.isVisible());

        page.reload();
        cartao.waitFor();
        assertTrue(cartao.isVisible());
    }

    @Test
    void st02_deveMarcarEDesmarcarPrioridade() {
        String titulo = "ST-02 tarefa importante";
        criarTarefaPelaInterface(titulo);

        Locator cartao = localizarCartao("#col-a-fazer", titulo);
        cartao.getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Priorizar")).click();

        Locator selo = cartao.locator(".badge");
        selo.waitFor();
        assertTrue(selo.isVisible());
        assertEquals("Prioritária", selo.textContent());
        Locator cartaoPrioritario = page.locator("#col-a-fazer .task-card.task-priority")
                .filter(new Locator.FilterOptions().setHasText(titulo));
        cartaoPrioritario.waitFor();
        assertTrue(cartaoPrioritario.isVisible());

        cartao.getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Tirar prioridade")).click();
        selo.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.DETACHED));
        assertFalse(cartaoPrioritario.isVisible());
    }

    @Test
    void st03_deveIniciarEConcluirTarefa() {
        String titulo = "ST-03 tarefa concluída";
        criarTarefaPelaInterface(titulo);

        Locator cartao = localizarCartao("#col-a-fazer", titulo);
        cartao.getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Começar")).click();

        Locator fazendo = localizarCartao("#col-fazendo", titulo);
        fazendo.waitFor();
        assertTrue(fazendo.isVisible());

        fazendo.getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Concluir")).click();

        Locator feita = localizarCartao("#col-feita", titulo);
        feita.waitFor();
        assertTrue(feita.isVisible());
        assertTrue(feita.locator(".tarefa-titulo.text-decoration-line-through").isVisible());
    }

    private void criarTarefaPelaInterface(String titulo) {
        page.locator("#nova-tarefa-titulo").fill(titulo);
        page.locator("#btn-adicionar").click();
        localizarCartao("#col-a-fazer", titulo).waitFor();
    }

    private Locator localizarCartao(String coluna, String titulo) {
        return page.locator(coluna + " .task-card").filter(
                new Locator.FilterOptions().setHasText(titulo));
    }
}
