# Relatório de testes do Kanban

A atividade verifica os requisitos RF-01 a RF-07 da lista de tarefas em três
níveis. O Kanban permite cadastrar, priorizar, cancelar, concluir e listar
tarefas. O formulário de pesquisa combina ID, título, status, prioridade e
período de data limite. A opção **Somente finalizadas** exibe as tarefas feitas.

## Cobertura por requisito

| Requisito | Unidade | Integração | Sistema |
|---|---|---|---|
| RF-01 · Cadastrar | Valores padrão e informados, título ausente, status inválido e ID duplicado | Cadastro, consulta e respostas 400 e 409 | ST-01 · Cadastro e recarga |
| RF-02 · Priorizar | Marcar, desmarcar, prioridade ausente e ID inexistente | Prioridade via PATCH e persistência | ST-02 · Marcar e desmarcar |
| RF-03 · Cancelar | Mudança de estado e ID inexistente | Cancelamento via PATCH e resposta 404 | ST-04 · Mover para Cancelada |
| RF-04 · Finalizar | Mudança de estado e ID inexistente | Finalização via PATCH e persistência | ST-03 · Começar e concluir |
| RF-05 · Listar | Listagem, lista vazia e busca por ID | Página inicial e consulta de tarefa pela API | ST-01 · Exibição no quadro após recarga |
| RF-06 · Listar finalizadas | Consulta pelo status Feita e lista vazia | Consulta no H2 e rota de finalizadas | ST-05 · Exibição exclusiva de finalizadas |
| RF-07 · Pesquisar | Normalização de texto, filtros, status inválido e período invertido | Pesquisa parcial, combinação de filtros e limites inclusivos | ST-05 · Pesquisa por título combinada com prioridade |

O cenário ST-06 valida a edição de título e a remoção persistente de uma tarefa
pelo navegador.

## Execução

Com JDK 21 e Maven, execute `mvn clean test`. Os testes de sistema usam o
Chromium em modo headless pelo Playwright. A primeira execução pode baixar o
navegador.

| Nível | Casos executados |
|---|---:|
| Unidade · 7 suítes por requisito | 70 |
| Integração · MockMvc e H2 | 7 |
| Sistema · Chromium | 6 |
| Total | 83 |

A execução no ambiente Cloud terminou com 83 testes aprovados, sem falhas,
erros ou casos ignorados.

## Dificuldades e pontos fortes

- O ambiente Cloud tinha o runtime do Java 21, mas faltava o compilador.
  A execução usou um JDK 21 em uma pasta de trabalho e o proxy do ambiente para
  resolver as dependências do Maven.
- As operações do Kanban atualizam o quadro de forma assíncrona. Os testes de
  sistema aguardam o estado esperado dos cartões e usam uma página nova por
  cenário.
- O Mockito isola as regras de negócio no serviço. A integração usa H2 em
  memória para verificar consultas e persistência sem alterar o banco em
  arquivo da aplicação.
- Os testes de navegador exercitam o formulário e os botões reais, cobrindo a
  ligação entre a interface, a API e a persistência.
