# servix-api
Servix é um sistema de gestão de serviços que centraliza o gerenciamento de clientes, orçamentos e ordens de serviço, além de oferecer controle financeiro de receitas, despesas e movimentações monetárias, proporcionando mais organização, eficiência e controle operacional.

## Configuração do banco de dados

Configure estas variáveis no ambiente de execução. No Render, use o host interno do PostgreSQL quando o banco e o serviço web estiverem na mesma região:

| Variável | Descrição | Padrão local |
| --- | --- | --- |
| `DB_HOST` | Host do PostgreSQL | `localhost` |
| `DB_PORT` | Porta do PostgreSQL | `5432` |
| `DB_NAME` | Nome do banco | `servix` |
| `DB_USER` | Usuário do banco | `postgres` |
| `DB_PASSWORD` | Senha do banco | (vazia) |
| `DB_SSLMODE` | Modo SSL do PostgreSQL | `disable` |

No Render, defina os valores conforme as informações de conexão do PostgreSQL. Use `DB_SSLMODE=require` quando a conexão escolhida exigir SSL. O Render define `PORT` automaticamente; a aplicação usa essa porta e assume `8080` localmente.

Opcionalmente, é possível substituir a configuração de conexão com as variáveis padrão do Spring Boot `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` e `SPRING_DATASOURCE_PASSWORD`. A URL deve estar no formato JDBC, por exemplo `jdbc:postgresql://host:5432/banco?sslmode=require`.

Para manter o serviço ativo, configure `APP_KEEP_ALIVE_URL` com o endereço público do endpoint de verificação, por exemplo `http://localhost:8080/ping`. Em ambiente local, o padrão mantém a chamada interna em `http://localhost:8080/ping`.

## Consulta de placas

Configure o token inicial da API externa pela variável `BUSCADOR_DADOS_CAR_TOKEN`, sem o prefixo `Bearer`. O POST da placa não envia `Authorization`; para consultar os dados, a aplicação tenta GET via `RestClient` com `Authorization: Bearer <token>` e usa Feign como fallback. Se os dois GETs falharem, solicita uma nova chave com o POST da placa, atualiza o token em memória e repete a consulta. Configure essa variável também no ambiente de produção (por exemplo, Render); o YAML não contém um token padrão.

## Docker e Render

O `Dockerfile` na raiz compila a aplicação com Java 26 e a executa em uma imagem Java menor. No Render, crie o serviço web usando o runtime **Docker** e configure as variáveis de banco acima, além de `JWT_SECRET`, `APP_CORS_ALLOWED_ORIGIN` e `BUSCADOR_DADOS_CAR_TOKEN` conforme o ambiente. A porta é lida automaticamente de `PORT`.
