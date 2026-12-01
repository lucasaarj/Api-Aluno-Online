# Infraestrutura com Docker

Este documento explica como executar a API Aluno Online e o banco PostgreSQL localmente usando Docker Compose.

## Pré-requisitos

- Docker instalado.
- Docker Compose disponível pelo comando `docker compose`.

## 1. Configurar as variáveis de ambiente

Na raiz do repositório, copie o arquivo de exemplo:

~~~bash
cp .env.example .env
~~~

Edite o arquivo `.env` e configure os valores usados pelo Docker Compose:

~~~env
DB_NAME=aluno_online
DB_USER=postgres
DB_PASSWORD=defina_uma_senha
JWT_SECRET=defina_uma_chave_secreta_com_pelo_menos_32_bytes
~~~

- `DB_NAME`: nome do banco PostgreSQL criado no container.
- `DB_USER`: usuário do banco.
- `DB_PASSWORD`: senha do usuário do banco.
- `JWT_SECRET`: chave usada para assinar os tokens JWT; deve ter pelo menos 32 bytes.

Utilize valores próprios. Não compartilhe o arquivo `.env` nem envie credenciais ou chaves secretas ao GitHub. O arquivo `.env` está listado no `.gitignore`; mantenha essa proteção.

## 2. Construir e iniciar os containers

Na raiz do projeto, execute:

~~~bash
docker compose up -d --build
~~~

O Compose inicia dois serviços:

- **db**: banco de dados PostgreSQL.
- **app**: API Java com Spring Boot.

A API aguarda o banco passar pelo healthcheck antes de iniciar. A imagem da aplicação é construída em duas etapas: uma etapa Maven/Java 21 para gerar o JAR e outra imagem com JRE 21 para executar a aplicação.

## 3. Verificar os serviços

Consulte o estado dos containers:

~~~bash
docker compose ps
~~~

Consulte o endpoint de saúde da API:

~~~bash
curl -i http://localhost:8080/actuator/health
~~~

Quando a aplicação estiver saudável, o endpoint retorna HTTP 200 e o status `UP`.

## 4. Acessar a API

Com os containers em execução:

- API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

As rotas protegidas exigem um JWT obtido pelo endpoint `POST /auth/login`. No Swagger UI, clique em **Authorize** e informe o token para testar essas rotas.

## 5. Consultar os logs

Para acompanhar os logs da API:

~~~bash
docker compose logs -f app
~~~

Para consultar os logs do banco:

~~~bash
docker compose logs -f db
~~~

Para sair da visualização dos logs, utilize `Ctrl+C`. Isso não encerra os containers.

## 6. Parar os containers

Para parar e remover os containers e a rede criada pelo Compose:

~~~bash
docker compose down
~~~

Os dados do PostgreSQL ficam no volume nomeado `postgres_data` e são preservados por esse comando. Não remova o volume se precisar manter os dados locais.

## 7. Executar novamente

Depois de configurar o arquivo `.env`, basta iniciar os serviços:

~~~bash
docker compose up -d
~~~

Se houver alterações no código ou no Dockerfile que precisem entrar na imagem, reconstrua a aplicação:

~~~bash
docker compose up -d --build app
~~~

## Observações

- O Docker Compose utiliza um PostgreSQL local em container. Esse banco é separado de qualquer banco externo, como o Supabase.
- As migrations do Flyway são executadas pela aplicação na inicialização para manter o esquema do banco versionado.
- O Dockerfile usa `mvn clean package -DskipTests` durante a construção da imagem. Execute os testes automatizados separadamente antes da entrega:

~~~bash
./mvnw clean test
~~~
