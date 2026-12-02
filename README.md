# LES-trabalho-02-testes

## Equipe de Desenvolvimento
- Francisco Everton Maciel Rodrigues
- Francisco Samily Silva de Souza
- Manoel Victor dos Santos Dias Ferreira
- Rhámede Maciel Alves

## Banco de dados

A aplicação usa H2 em arquivo local (`data/lista_tarefas.mv.db`), sem precisar instalar ou configurar outro servidor de banco. Os dados permanecem após reiniciar a aplicação. O console web fica disponível em `/h2-console`; use a URL JDBC `jdbc:h2:file:./data/lista_tarefas`, usuário `sa` e senha vazia.

Os testes usam automaticamente um banco H2 em memória, separado do arquivo local. Assim, os testes de integração não alteram os dados de desenvolvimento.


## Requisitos

| Identificador | Descrição                           |
| ------------- | ----------------------------------- |
| RF-01         | Cadastro de nova tarefa             |
| RF-02         | Assinalar a tarefa como prioridade  |
| RF-03         | Cancelar uma tarefa existente       |
| RF-04         | Finalizar uma tarefa                |
| RF-05         | Listar as tarefas existentes        |
| RF-06         | Listar tarefas finalizadas          |
| RF-07         | Pesquisar por atributos das tarefas |

## API

A API REST usa o prefixo `/api/tarefas`. Uma tarefa contém `id` (UUID), `titulo`,
`status` (`A Fazer`, `Fazendo`, `Feita` ou `Cancelada`) e `prioridade` (booleano).
Tarefas novas começam com status `A Fazer` e sem prioridade. O título é obrigatório.
`dataLimite` é opcional e usa o formato `AAAA-MM-DD`.

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/api/tarefas` | Lista tarefas; aceita filtros opcionais `id`, `titulo`, `status`, `prioridade`, `dataLimiteDe` e `dataLimiteAte` |
| `GET` | `/api/tarefas/finalizadas` | Lista somente tarefas com status `Feita` |
| `GET` | `/api/tarefas/{id}` | Consulta uma tarefa |
| `POST` | `/api/tarefas` | Cadastra uma tarefa; recebe `titulo` e, opcionalmente, `id`, `status`, `prioridade` e `dataLimite` |
| `PUT` | `/api/tarefas/{id}` | Atualiza os atributos enviados (`titulo`, `status`, `prioridade` e/ou `dataLimite`) |
| `PATCH` | `/api/tarefas/{id}/prioridade` | Define a prioridade com `{"prioridade": true}` ou `false` |
| `PATCH` | `/api/tarefas/{id}/cancelar` | Altera o status para `Cancelada` |
| `PATCH` | `/api/tarefas/{id}/finalizar` | Altera o status para `Feita` |
| `DELETE` | `/api/tarefas/{id}` | Exclui uma tarefa permanentemente |

Os filtros de texto por `id` e `titulo` não diferenciam maiúsculas de minúsculas e
aceitam correspondência parcial. `status` aceita os valores indicados acima e
`prioridade` aceita `true` ou `false`. `dataLimiteDe` e `dataLimiteAte` filtram
tarefas pelo período de prazo, incluindo as datas informadas; ambos são opcionais.
IDs inexistentes retornam `404`; dados inválidos retornam `400`.

## Interface web

O quadro Kanban fica disponível na raiz da aplicação (`http://localhost:8080/`).
Os arquivos de apresentação ficam em `src/main/resources/templates` e
`src/main/resources/static`. A interface permite criar tarefas com data limite
opcional, editar, priorizar, cancelar, excluir e mover tarefas entre colunas.
No formulário de pesquisa, os filtros por ID, título, status, prioridade e período
de data limite podem ser combinados. Selecione **Somente finalizadas** no campo
**Status** e clique em **Pesquisar** para ver apenas as tarefas concluídas.

## Executar e testar

Requer Java 21 e Maven. Inicie a aplicação com `mvn spring-boot:run` e execute os
testes com `mvn test`. A aplicação usa o H2 em arquivo configurado acima; os testes
usam um banco em memória isolado.

A cobertura por requisito e os resultados da suíte estão no [relatório de testes](RELATORIO.md).
