Ran list project files
Analyzed pom.xml:L1-123
Analyzed README.md:L1-56
Analyzed Tarefa.java:L1-65
Analyzed TarefaService.java:L1-131
Analyzed TarefaRepository.java:L1-25
Analyzed TarefaController.java:L1-83
Analyzed PrioridadeRequest.java:L1-4
Analyzed TarefaRequest.java:L1-4
Analyzed PaginaController.java:L1-12
Analyzed ListaTarefasApplication.java:L1-11
Analyzed application.properties:L1-10
Analyzed application.properties:L1-9
Analyzed index.html:L1-54
Analyzed app.js:L1-215
Canceled list test dependencies in project
Listed 1 task
Killed task List test dependencies in project
Searched "spring-boot-starter-webmvc-test" WebMvcTest DataJpaTest package name Spring Boot 4
Searched "AutoConfigureMockMvc" package Spring Boot 4

Com base no PDF do trabalho e na análise do código atual do projeto (Spring Boot `4.2.0` + Java `21` + H2), montei o guia completo com **classes alvo**, **mapeamento de casos de teste por requisito e nível**, **fluxo de execução** e **exemplos de código** compatíveis com a versão do Spring Boot configurada no seu [pom.xml](file:///c:/Users/batat/Documents/Code/ADS/LES/LES-trabalho-02-testes/pom.xml).

> [!IMPORTANT]
> **Alertas encontrados no projeto atual antes de começar os testes**
> 1. **Lacunas na interface web para o critério do PDF:** O trabalho exige que todas as ações de **RF-01 a RF-07** estejam disponíveis **via interface web**. Hoje, o backend implementa tudo, mas [index.html](file:///c:/Users/batat/Documents/Code/ADS/LES/LES-trabalho-02-testes/src/main/resources/templates/index.html) e [app.js](file:///c:/Users/batat/Documents/Code/ADS/LES/LES-trabalho-02-testes/src/main/resources/static/app.js):
     >    - **Não têm campos/botões de busca para RF-07** (`id`, `titulo`, `status`, `prioridade`) nem filtro/listagem dedicada para **RF-06** usando `/api/tarefas/finalizadas` (apenas exibem a coluna `Feita`).
>    - Em **RF-04**, o botão `Concluir` só aparece para tarefas em `Fazendo` e chama `PUT /api/tarefas/{id}` (não `PATCH /api/tarefas/{id}/finalizar`).
>    - Em **RF-02**, o botão `Priorizar` chama `PUT /api/tarefas/{id}` (não `PATCH /api/tarefas/{id}/prioridade`).
> 2. **Dependência de teste E2E (Sistema):** O [pom.xml](file:///c:/Users/batat/Documents/Code/ADS/LES/LES-trabalho-02-testes/pom.xml) já traz `spring-boot-starter-data-jpa-test` e `spring-boot-starter-webmvc-test`, mas ainda **não possui** biblioteca de automação de navegador (ex.: Selenium WebDriver ou Playwright) para automatizar os 5+ testes de sistema na interface web.
> 3. **Regra do trabalho:** Use os exemplos abaixo apenas como referência estrutural; lembre-se de redigir os testes da equipe manualmente conforme orientado no enunciado.

---

## 1. Guia de classes: o que testar e em qual nível

| Classe / Arquivo | Deve testar? | Nível indicado | O que validar |
| :--- | :--- | :--- | :--- |
| [TarefaService.java](file:///c:/Users/batat/Documents/Code/ADS/LES/LES-trabalho-02-testes/src/main/java/br/edu/les/listatarefas/service/TarefaService.java) | **Sim (prioridade máxima)** | Unidade (e Integração) | Regras de negócio, validações de título/status, geração de UUID, exceções `400`/`404`/`409`. |
| [Tarefa.java](file:///c:/Users/batat/Documents/Code/ADS/LES/LES-trabalho-02-testes/src/main/java/br/edu/les/listatarefas/modelo/Tarefa.java) | **Sim (básico / indireto)** | Unidade | Constantes de status, construtor, getters/setters de `titulo`, `status` e `prioridade`. |
| [TarefaRepository.java](file:///c:/Users/batat/Documents/Code/ADS/LES/LES-trabalho-02-testes/src/main/java/br/edu/les/listatarefas/repository/TarefaRepository.java) | **Sim** | Integração (`@DataJpaTest`) | Query JPQL `pesquisar(...)` (filtros nulos, `LIKE` case-insensitive) e `findByStatus(...)` no H2. |
| [TarefaController.java](file:///c:/Users/batat/Documents/Code/ADS/LES/LES-trabalho-02-testes/src/main/java/br/edu/les/listatarefas/controller/TarefaController.java) | **Sim** | Integração (`MockMvc`) | Rotas REST `/api/tarefas/**`, status HTTP (`201`, `200`, `204`, `400`, `404`, `409`), header `Location` e JSON. |
| [PaginaController.java](file:///c:/Users/batat/Documents/Code/ADS/LES/LES-trabalho-02-testes/src/main/java/br/edu/les/listatarefas/controller/PaginaController.java) | **Sim (simples)** | Integração (`MockMvc`) | `GET /` retornando HTTP `200` e a view `"index"`. |
| [index.html](file:///c:/Users/batat/Documents/Code/ADS/LES/LES-trabalho-02-testes/src/main/resources/templates/index.html) + [app.js](file:///c:/Users/batat/Documents/Code/ADS/LES/LES-trabalho-02-testes/src/main/resources/static/app.js) | **Sim** | Sistema (E2E no navegador) | Fluxos completos do usuário no Kanban (formulário, botões, drag-and-drop, persistência após reload). |
| [TarefaRequest.java](file:///c:/Users/batat/Documents/Code/ADS/LES/LES-trabalho-02-testes/src/main/java/br/edu/les/listatarefas/dto/TarefaRequest.java) / [PrioridadeRequest.java](file:///c:/Users/batat/Documents/Code/ADS/LES/LES-trabalho-02-testes/src/main/java/br/edu/les/listatarefas/dto/PrioridadeRequest.java) | **Não isoladamente** | — | `record`s sem lógica própria; já são cobertos nos testes de Service e Controller. |
| [ListaTarefasApplication.java](file:///c:/Users/batat/Documents/Code/ADS/LES/LES-trabalho-02-testes/src/main/java/br/edu/les/listatarefas/ListaTarefasApplication.java) | **Não isoladamente** | — | Apenas bootstrap do Spring Boot; validada quando o contexto sobe no `@SpringBootTest`. |

---

## 2. Mapeamento dos Casos de Teste

### A) Testes de Unidade — mínimo de 1 suíte para cada requisito (RF-01 a RF-07)
Alvo: [TarefaService.java](file:///c:/Users/batat/Documents/Code/ADS/LES/LES-trabalho-02-testes/src/main/java/br/edu/les/listatarefas/service/TarefaService.java) isolado com **Mockito** (`@Mock TarefaRepository`). Você pode organizar em 7 classes (ex.: `RF01CadastroTarefaTest` ... `RF07PesquisaTarefaTest`) ou em 7 classes internas `@Nested` dentro de `TarefaServiceTest`.

| Requisito | Método(s) em `TarefaService` | Cenários de teste mapeados |
| :--- | :--- | :--- |
| **RF-01: Cadastrar tarefa** | `criar(TarefaRequest)` | • Título válido sem `id`/`status`/`prioridade`: gera UUID, faz `trim()` no título, define status `"A Fazer"` e `prioridade = false`.<br>• Informando `id`, `status` (`"Fazendo"`) e `prioridade = true` válidos: preserva valores informados.<br>• Título `null` ou em branco (`"   "`): lança `ResponseStatusException` com `400 BAD_REQUEST`.<br>• Status inválido (ex.: `"Pendente"`): lança `400 BAD_REQUEST`.<br>• `id` já existente (`existsById == true`): lança `409 CONFLICT` e **não** chama `save`. |
| **RF-02: Assinalar prioridade** | `definirPrioridade(id, PrioridadeRequest)` | • Marcar `prioridade = true` em tarefa existente: altera para `true` e salva.<br>• Remover `prioridade = false`: altera para `false` e salva.<br>• `request.prioridade() == null`: lança `400 BAD_REQUEST` sem consultar/salvar.<br>• `id` inexistente: lança `404 NOT_FOUND`. |
| **RF-03: Cancelar tarefa** | `cancelar(id)` | • Tarefa existente (ex.: em `"A Fazer"` ou `"Fazendo"`): muda `status` para `"Cancelada"` e salva.<br>• `id` inexistente: lança `404 NOT_FOUND`. |
| **RF-04: Finalizar tarefa** | `finalizar(id)` | • Tarefa existente: muda `status` para `"Feita"` e salva.<br>• `id` inexistente: lança `404 NOT_FOUND`. |
| **RF-05: Listar tarefas existentes** | `listar(null, null, null, null)` e `buscar(id)` | • Sem filtros: repassa `(null, null, null, null)` para `repository.pesquisar(...)` e retorna a lista.<br>• Lista vazia no repositório: retorna lista vazia sem erro.<br>• `buscar(id)` com ID existente retorna a tarefa; com ID inexistente lança `404 NOT_FOUND`. |
| **RF-06: Listar tarefas finalizadas** | `listarFinalizadas()` | • Chama `repository.findByStatus("Feita")` e retorna somente as tarefas retornadas pelo repositório.<br>• Quando não há tarefas `"Feita"`, retorna lista vazia. |
| **RF-07: Pesquisar por atributos** | `listar(id, titulo, status, prioridade)` | • Textos com espaços (`"  estudar  "`) sofrem `trim()` via `textoOuNulo(...)`; strings em branco (`"   "`) viram `null`.<br>• Filtro combinado (`id`, `titulo`, `status` válido, `prioridade`): repassa valores tratados ao `repository.pesquisar(...)`.<br>• `status` inválido no filtro: lança `400 BAD_REQUEST` antes de consultar o repositório. |

*(Dica extra: também vale testar `atualizar` e `excluir` de `TarefaService` como apoio aos fluxos de edição/exclusão da interface).*

---

### B) Testes de Integração — mínimo de 5 testes
Aqui validamos a integração real entre **Controller ↔ Service ↔ Repository ↔ Banco H2 em memória** ([src/test/resources/application.properties](file:///c:/Users/batat/Documents/Code/ADS/LES/LES-trabalho-02-testes/src/test/resources/application.properties)).

1. **IT-01 (JPA / H2) — Pesquisa parcial e case-insensitive (`TarefaRepository.pesquisar`):** Inserir tarefas reais no H2 e verificar que buscar por `titulo = "relat"` encontra `"Enviar Relatório"` (ignorando maiúsculas/minúsculas), e que buscar com `id` parcial + `prioridade = true` filtra corretamente.
2. **IT-02 (JPA / H2) — Listagem apenas de finalizadas (`TarefaRepository.findByStatus`):** Persistir tarefas nos 4 status (`A Fazer`, `Fazendo`, `Feita`, `Cancelada`) e garantir que `findByStatus("Feita")` retorne exclusivamente as tarefas `Feita`.
3. **IT-03 (API + Banco) — Ciclo de cadastro e consulta (`POST /api/tarefas` + `GET /api/tarefas/{id}`):** Enviar JSON válido, validar HTTP `201 Created`, header `Location: /api/tarefas/{id}` e confirmar que o `GET` seguinte recupera o registro salvo no H2 com `status = "A Fazer"`.
4. **IT-04 (API + Banco) — Transições de estado via endpoints `PATCH`:** Criar uma tarefa, chamar `PATCH /api/tarefas/{id}/prioridade` (`{"prioridade": true}`), `PATCH /api/tarefas/{id}/finalizar` e `PATCH /api/tarefas/{id}/cancelar`, verificando no retorno JSON e no H2 que os estados persistiram corretamente.
5. **IT-05 (API + Banco) — Regras de erro HTTP (`400`, `404`, `409`):** Tentar criar tarefa sem título (`400`), criar duas tarefas com mesmo `id` (`409 Conflict`) e cancelar/buscar um `id` inexistente (`404 Not Found`).
6. **IT-06 (API + Banco) — `GET /api/tarefas` com query params combinados e `GET /api/tarefas/finalizadas`:** Popular o H2 e testar `?titulo=...&status=...&prioridade=true`, além do endpoint `/api/tarefas/finalizadas`.
7. **IT-07 (Web MVC) — Renderização da página inicial:** `GET /` via `MockMvc` retornando status `200` e view `index`.

---

### C) Testes de Sistema (E2E) — mínimo de 5 testes
Executados contra a aplicação completa (`@SpringBootTest(webEnvironment = RANDOM_PORT)`) controlando o navegador real sobre [index.html](file:///c:/Users/batat/Documents/Code/ADS/LES/LES-trabalho-02-testes/src/main/resources/templates/index.html) e [app.js](file:///c:/Users/batat/Documents/Code/ADS/LES/LES-trabalho-02-testes/src/main/resources/static/app.js).

1. **ST-01 (RF-01 + RF-05) — Cadastrar e listar tarefa na interface:** Preencher `#nova-tarefa-titulo`, clicar em `#btn-adicionar`, validar que o cartão aparece dentro de `#col-a-fazer`, recarregar a página (`F5`) e confirmar que a tarefa continua lá.
2. **ST-02 (RF-02) — Marcar e desmarcar prioridade:** Clicar no botão `Priorizar` do cartão, verificar o selo `Prioritária` e a classe `.task-priority`; depois clicar em `Tirar prioridade` e validar a remoção do selo.
3. **ST-03 (RF-04) — Iniciar e finalizar tarefa:** Clicar em `Começar` (move para `#col-fazendo`), depois clicar em `Concluir` (move para `#col-feita`) e validar que o título ganha a classe `text-decoration-line-through`.
4. **ST-04 (RF-03) — Cancelar tarefa existente:** Em uma tarefa em `A Fazer` ou `Fazendo`, clicar em `Cancelar`, confirmar que o cartão foi para `#col-cancelada` e que o botão `Cancelar` não é mais exibido.
5. **ST-05 (RF-06 / RF-07) — Filtrar tarefas finalizadas e pesquisar por atributos na UI:** *(Após adicionar o campo de busca e o filtro de finalizadas na interface web)* Digitar parte do título ou selecionar status/prioridade e validar que apenas os cartões correspondentes permanecem visíveis no quadro; acionar a visualização de finalizadas e validar que só tarefas `Feita` aparecem.
6. **ST-06 (Bônus) — Editar título e excluir tarefa:** Acionar `Editar` (respondendo ao `prompt`) e `Excluir` (aceitando o `confirm`), validando atualização imediata e remoção definitiva após recarregar.

---

## 3. Fluxo de Execução

### Fluxo da arquitetura vs. onde cada teste atua
```text
[Navegador / DOM] ──fetch──▶ [TarefaController] ──▶ [TarefaService] ──▶ [TarefaRepository] ──▶ [H2]
       ▲                             ▲                      ▲                     ▲               ▲
       │                             │                      │                     │               │
       │                             │              Testes de Unidade             │               │
       │                             │          (Service isolado c/ Mockito)      │               │
       │                             │                                            │               │
       │                             └─────────── Testes de Integração ───────────┴───────────────┘
       │                                      (@DataJpaTest / @SpringBootTest + MockMvc + H2 mem)
       │
       └───────────────────────── Testes de Sistema (E2E no Navegador) ───────────────────────────┘
                                  (@SpringBootTest RANDOM_PORT + Playwright/Selenium)
```

### Fluxo de execução no Maven (`mvn test`)
1. Ao rodar `mvn test`, o **Maven Surefire Plugin** descobre automaticamente todas as classes em `src/test/java` terminadas em `*Test.java` (ou iniciadas por `Test*.java`).
2. **Perfil de banco de teste:** Como existe [src/test/resources/application.properties](file:///c:/Users/batat/Documents/Code/ADS/LES/LES-trabalho-02-testes/src/test/resources/application.properties), qualquer teste Spring (`@DataJpaTest` ou `@SpringBootTest`) sobe usando `jdbc:h2:mem:lista_tarefas_test` com `ddl-auto=create-drop`, **sem tocar** no banco local `data/lista_tarefas.mv.db`.
3. **Ordem prática recomendada durante o desenvolvimento:**
    - **Passo 1:** Escrever e rodar os **Testes de Unidade** (não sobem Spring nem banco; rodam em milissegundos).
    - **Passo 2:** Escrever e rodar os **Testes de Integração** (limpando a base com `repository.deleteAll()` no `@BeforeEach` ou usando `@Transactional` no `@DataJpaTest` para não vazar dados entre testes).
    - **Passo 3:** Ajustar as lacunas de **RF-06/RF-07** na UI ([index.html](file:///c:/Users/batat/Documents/Code/ADS/LES/LES-trabalho-02-testes/src/main/resources/templates/index.html) e [app.js](file:///c:/Users/batat/Documents/Code/ADS/LES/LES-trabalho-02-testes/src/main/resources/static/app.js)), adicionar Selenium ou Playwright ao `pom.xml` e rodar os **Testes de Sistema**.

---

## 4. Exemplos de Código (Spring Boot 4.2.0 / JUnit 5)

> [!NOTE]
> No **Spring Boot 4**, as anotações de slice de teste mudaram de pacote em relação ao Spring Boot 3:
> - `@WebMvcTest`: `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest`
> - `@AutoConfigureMockMvc`: `org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc`
> - `@DataJpaTest`: `org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest`

### Exemplo 1 — Teste de Unidade (`TarefaServiceTest.java`)
Estrutura com `@Nested` agrupando as suítes por requisito funcional:

```java
package br.edu.les.listatarefas.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;

import br.edu.les.listatarefas.dto.TarefaRequest;
import br.edu.les.listatarefas.modelo.Tarefa;
import br.edu.les.listatarefas.repository.TarefaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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

            Tarefa criada = service.criar(new TarefaRequest(null, "  Estudar testes  ", null, null));

            assertNotNull(criada.getId());
            assertEquals("Estudar testes", criada.getTitulo());
            assertEquals(Tarefa.STATUS_A_FAZER, criada.getStatus());
            assertFalse(criada.isPrioridade());
            verify(repository).save(any(Tarefa.class));
        }

        @Test
        void deveLancarBadRequestQuandoTituloForEmBranco() {
            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> service.criar(new TarefaRequest(null, "   ", null, false)));

            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            verify(repository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("RF-03: Cancelar tarefa existente")
    class CancelarTests {

        @Test
        void deveAlterarStatusParaCancelada() {
            Tarefa existente = new Tarefa("1", "Revisar PR", Tarefa.STATUS_A_FAZER, false);
            when(repository.findById("1")).thenReturn(Optional.of(existente));
            when(repository.save(any(Tarefa.class))).thenAnswer(inv -> inv.getArgument(0));

            Tarefa cancelada = service.cancelar("1");

            assertEquals(Tarefa.STATUS_CANCELADA, cancelada.getStatus());
        }
    }
}
```

### Exemplo 2A — Teste de Integração com Banco H2 (`TarefaRepositoryIT.java`)
Valida a query JPQL real de `TarefaRepository` no H2 em memória:

```java
package br.edu.les.listatarefas.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import br.edu.les.listatarefas.modelo.Tarefa;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
class TarefaRepositoryIT {

    @Autowired
    private TarefaRepository repository;

    @Test
    void devePesquisarPorTituloParcialCaseInsensitiveEPrioridade() {
        repository.save(new Tarefa("t1", "Implementar Testes Unitários", Tarefa.STATUS_A_FAZER, true));
        repository.save(new Tarefa("t2", "Implementar Front-end", Tarefa.STATUS_FEITA, false));

        List<Tarefa> resultado = repository.pesquisar(null, "testes", null, true);

        assertEquals(1, resultado.size());
        assertEquals("t1", resultado.get(0).getId());
    }
}
```

### Exemplo 2B — Teste de Integração API + Service + H2 (`TarefaControllerIT.java`)
Valida o fluxo HTTP completo passando por Controller, Service, Repository e H2:

```java
package br.edu.les.listatarefas.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import br.edu.les.listatarefas.repository.TarefaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class TarefaControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TarefaRepository repository;

    @BeforeEach
    void limparBanco() {
        repository.deleteAll();
    }

    @Test
    void deveCadastrarEListarTarefaNoBancoDeTeste() throws Exception {
        mockMvc.perform(post("/api/tarefas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":"abc-123","titulo":"Escrever relatório","prioridade":true}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/tarefas/abc-123"))
                .andExpect(jsonPath("$.status").value("A Fazer"));

        mockMvc.perform(get("/api/tarefas/abc-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Escrever relatório"))
                .andExpect(jsonPath("$.prioridade").value(true));
    }
}
```

### Exemplo 3 — Teste de Sistema E2E com Navegador (`SistemaKanbanE2ETest.java`)
Exemplo usando **Playwright for Java** (ou equivalente em **Selenium WebDriver**) após adicionar a dependência com `<scope>test</scope>` no [pom.xml](file:///c:/Users/batat/Documents/Code/ADS/LES/LES-trabalho-02-testes/pom.xml):

```java
package br.edu.les.listatarefas.sistema;

import static org.junit.jupiter.api.Assertions.*;

import br.edu.les.listatarefas.repository.TarefaRepository;
import com.microsoft.playwright.*;
import org.junit.jupiter.api.*;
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
    static void iniciarBrowser() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
    }

    @AfterAll
    static void fecharBrowser() {
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }

    @BeforeEach
    void preparar() {
        repository.deleteAll();
        page = browser.newPage();
        page.navigate("http://localhost:" + port + "/");
    }

    @Test
    void deveCadastrarTarefaPelaInterfaceWebEManterAposReload() {
        page.fill("#nova-tarefa-titulo", "Testar fluxo E2E");
        page.check("#nova-tarefa-prioridade");
        page.click("#btn-adicionar");

        Locator cartao = page.locator("#col-a-fazer .task-card",
                new Page.LocatorOptions().setHasText("Testar fluxo E2E"));
        cartao.waitFor();

        assertTrue(cartao.locator(".badge", new Locator.LocatorOptions().setHasText("Prioritária")).isVisible());

        page.reload();
        cartao.waitFor();
        assertTrue(cartao.isVisible());
    }
}
```

---

## Próximos passos sugeridos para a equipe
1. **Decidir sobre a UI de RF-06 e RF-07:** Se forem completar a interface web para atender 100% do critério do PDF, adicionem os campos de filtro/pesquisa em [index.html](file:///c:/Users/batat/Documents/Code/ADS/LES/LES-trabalho-02-testes/src/main/resources/templates/index.html) e a chamada com query string em [app.js](file:///c:/Users/batat/Documents/Code/ADS/LES/LES-trabalho-02-testes/src/main/resources/static/app.js) (além de revisar o botão de finalizar para tarefas em `A Fazer`, se desejarem).
2. **Escolher a ferramenta dos testes de sistema** (Playwright ou Selenium) para incluir no `pom.xml`.
3. **Anotar dificuldades e pontos fortes** durante a escrita das suítes (ex.: isolamento do banco H2 em memória vs. arquivo, necessidade de adaptar a UI para testabilidade e requisitos) para compor o **relatório final** exigido no PDF.

Se quiser, posso te ajudar a detalhar os casos de teste de algum requisito específico (ex.: como desenhar os filtros de RF-06/RF-07 na UI para facilitar os testes de sistema) ou revisar o esqueleto do relatório final da equipe.