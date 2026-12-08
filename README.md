# LoginApp

Aplicação Java/Spring Boot que oferece login com sessão, um servidor OAuth 2.0/OpenID Connect e endpoints BFF para integração com um frontend.

O projeto também mantém cadastros de usuários, empresas, sistemas, papéis e permissões no MySQL. A lista de sistemas exibida para cada usuário depende das associações cadastradas no banco.

## Tecnologias

- Java 17
- Spring Boot
- Spring Security
- Spring Authorization Server e OpenID Connect
- OAuth 2.0 Authorization Code com PKCE
- MySQL 8.4
- Redis 7 e Spring Session
- Docker e Docker Compose
- Thymeleaf

## Pré-requisitos

- Docker Engine com o plugin Docker Compose
- Uma chave PKCS#12 para assinatura dos tokens
- A rede Docker externa `onemanager-net`, exigida pelo `compose.yaml`

Para criar essa rede em um ambiente local onde ela ainda não exista:

```sh
docker network create onemanager-net
```

## Configuração

Crie um arquivo `.env` na raiz do projeto. O `.env.example` atual pode estar desatualizado em relação ao `compose.yaml`; confira se o arquivo contém todas as variáveis abaixo e os nomes estão escritos corretamente.

```dotenv
DB_USER=loginapp
DB_PASSWORD=defina-uma-senha
MYSQL_ROOT_PASSWORD=defina-uma-senha-root

BFF_CLIENT_SECRET=defina-um-segredo-para-o-cliente-bff
BFF_CALLBACK_URI=http://localhost:9000/bff/callback
BFF_AUTHORIZATION_URI=http://localhost:9000/oauth2/authorize

JWK_KEYSTORE_PASSWORD=senha-do-arquivo-pkcs12
APP_PUBLIC_URL=http://localhost:9000

SYSTEM_REGISTRY_CLIENT_ID=defina-o-id-do-cliente-de-registro
SYSTEM_REGISTRY_CLIENT_SECRET=defina-o-segredo-do-cliente-de-registro
```

Coloque a chave do servidor de autorização em:

```text
secrets/auth-server.p12
```

O alias esperado no arquivo PKCS#12 é `loginapp-signing`. Não versione o arquivo da chave nem credenciais reais.

O cliente BFF usa o identificador `bff-client`. A URI informada em `BFF_CALLBACK_URI` precisa corresponder à URI de redirecionamento registrada pelo servidor.

> **Atenção:** a configuração atual define o issuer OAuth como `http://localhost:9000` e permite CORS de `http://localhost:4200`. Para uso a partir de outros hosts ou em produção, essas configurações precisam ser ajustadas no código e protegidas com HTTPS.

## Executar com Docker Compose

Na pasta do projeto:

```sh
docker compose config --quiet
docker compose up -d --build
docker compose ps
```

Confira se MySQL e Redis estão `healthy` e se o serviço `app` está em execução. Acompanhe os logs com:

```sh
docker compose logs -f app
docker compose logs -f mysql
docker compose logs -f redis
```

A aplicação fica disponível em:

```text
http://localhost:9000
```

## Encerrar e persistência

Para parar os serviços mantendo os dados:

```sh
docker compose down
```

Os dados do MySQL e do Redis são mantidos nos volumes `mysql_data` e `redis_data`.

Para remover os containers e também apagar os dados persistidos:

```sh
docker compose down -v
```

Os scripts de `mysql/init/` são executados pelo MySQL somente quando o volume de dados é inicializado pela primeira vez. Alterações posteriores no esquema devem ser aplicadas por uma estratégia de migração ou por comandos explícitos no banco.

## Fluxos e endpoints

### Cadastro e login web

- `GET /register`: exibe o formulário de cadastro de usuário.
- `POST /auth/register`: valida e cadastra o usuário; após o cadastro, autentica-o e redireciona para o cadastro da empresa.
- `GET /companyRegister`: exibe o formulário de empresa.
- `POST /companyRegister`: recebe os dados da empresa.
- `GET /login`: exibe a página de login.
- `POST /login`: processado pelo Spring Security para autenticar e iniciar a sessão.

As senhas de usuário são armazenadas como hash BCrypt. O login utiliza o e-mail como identificador.

### BFF e OAuth/OIDC

- `GET /bff/login`: inicia o Authorization Code com PKCE.
- `GET /bff/callback`: valida o retorno OAuth, troca o código por tokens e guarda os tokens na sessão do servidor.
- `GET /bff/me`: retorna o estado e o identificador do usuário autenticado.
- `GET /bff/me/systems`: retorna os sistemas disponíveis ao usuário.
- `POST /bff/refresh`: tenta renovar os tokens usando o refresh token da sessão.
- `POST /bff/logout`: encerra a sessão.
- `GET /bff/csrf`: disponibiliza o token CSRF para o frontend.

O access token tem duração configurada de 10 minutos e o refresh token, de 7 dias. O refresh token é rotacionado durante a renovação.

### Registro de sistemas

O endpoint `PUT /api/registry/systems/{systemCode}` registra um sistema se ele ainda não existir e retorna seus dados. A chamada precisa de um access token obtido pelo fluxo `client_credentials`, com o escopo `system.register`.

O `systemCode` do caminho precisa ser igual ao `client_id` presente no token. Se o sistema já estiver registrado, o endpoint retorna o registro existente sem atualizar seus dados.

## Como os sistemas aparecem no menu

O endpoint `/bff/me/systems` considera as associações no banco. Para que um sistema apareça, é necessário que:

1. O usuário esteja associado a uma empresa pelo campo `company_id`.
2. A empresa tenha um vínculo ativo com o sistema em `company_system`.
3. O usuário tenha um vínculo ativo em `user_role` com um papel ativo.
4. Esse papel pertença à mesma empresa e esteja associado ao sistema ativo.

As permissões do papel são mantidas por meio de `role_permission`.

**Limitação atual:** o código de cadastro da empresa cria uma associação em `company_managing`, mas o `MenuService` usa `user.company` para encontrar a empresa. O fluxo de cadastro também não cria automaticamente papel e vínculo em `user_role`. Portanto, essas associações precisam estar presentes para que o sistema seja listado. O README antigo descrevia o primeiro usuário como administrador automático, mas essa atribuição não está implementada no fluxo atual.

## Estrutura do projeto

```text
.
├── compose.yaml
├── Dockerfile
├── pom.xml
├── mysql/
│   └── init/             # tabelas de persistência OAuth
├── secrets/              # chave PKCS#12 local; não versionar
└── src/
    └── main/
        ├── java/         # controllers, serviços, entidades e configuração
        └── resources/
            ├── templates/ # páginas Thymeleaf
            └── static/    # CSS, fontes e imagens
```