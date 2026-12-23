# Applications Manager API

| Prefixo | Finalidade |
|---|---|
| `feat` | Nova funcionalidade |
| `fix` | Correção de problema |
| `refactor` | Refatoração |
| `test` | Testes |
| `docs` | Documentação |
| `chore` | Configurações e manutenção |
| `build` | Dependências e build |
| `ci` | Integração contínua |



| Método | Finalidade habitual | Exemplo futuro |
|---|---|---|
| GET | Consultar recursos | Consultar usuário |
| POST | Criar recursos ou executar operações | Cadastrar usuário |
| PUT | Substituir um recurso | Atualizar um perfil completo |
| PATCH | Alterar parcialmente um recurso | Alterar nome |
| DELETE | Solicitar remoção de um recurso | Solicitar exclusão da conta |




| Código | Nome | Significado |
|---|---|---|
| 200 | OK | Operação realizada com sucesso |
| 201 | Created | Recurso criado |
| 204 | No Content | Sucesso sem corpo de resposta |
| 400 | Bad Request | Requisição inválida |
| 401 | Unauthorized | Autenticação necessária ou inválida |
| 403 | Forbidden | Acesso negado |
| 404 | Not Found | Recurso inexistente |
| 409 | Conflict | Conflito com o estado atual |
| 500 | Internal Server Error | Erro interno inesperado |