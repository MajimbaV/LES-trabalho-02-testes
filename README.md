# LES-trabalho-02-testes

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