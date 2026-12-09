# Biblioteca Virtual · POOW2

API REST para organizar um catálogo pessoal de leitura. Cada leitor pode cadastrar livros, buscar por título ou autor, registrar leituras e notas de 0 a 5 e consultar as próprias estatísticas. Os gêneros são compartilhados e mantidos por administradores.

O projeto usa Java 21, Spring Boot, Spring Data JPA/Hibernate, PostgreSQL, Flyway, Bean Validation, Spring Security com BCrypt e JWT, e Springdoc/OpenAPI. Os endpoints trabalham com DTOs. As listagens e estatísticas usam projeções do Spring Data JPA.

## Executar no IntelliJ IDEA

1. Abra esta pasta como projeto Maven. Use um JDK 21 ou mais recente.
2. Crie um banco PostgreSQL vazio, como `biblioteca_virtual`. A instalação do PostgreSQL deve oferecer a collation ICU `und-x-icu`. O Flyway cria as tabelas e os gêneros iniciais.
3. Em **Run → Edit Configurations**, crie ou selecione a configuração de `BibliotecaVirtualApplication` e informe as variáveis de ambiente abaixo.
4. Execute `BibliotecaVirtualApplication`. A API atende em `http://localhost:8080` e a documentação em `http://localhost:8080/swagger-ui.html`.

| Variável | Valor |
| --- | --- |
| `DB_URL` | URL JDBC, como `jdbc:postgresql://localhost:5432/biblioteca_virtual`. Esse endereço é o padrão. |
| `DB_USER` | Usuário do PostgreSQL com permissão para executar as migrations nesse banco. |
| `DB_PASSWORD` | Senha desse usuário. |
| `JWT_SECRET` | Chave aleatória de pelo menos 32 bytes, codificada em Base64. |
| `SERVER_PORT` | Porta HTTP. O padrão é `8080`. |

Para gerar localmente o valor de `JWT_SECRET` com PowerShell 7:

```powershell
[Convert]::ToBase64String([System.Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
```

Com as mesmas variáveis configuradas no terminal, execute `mvn spring-boot:run`. Para gerar o JAR, execute `mvn package`.

## Endpoints

| Método e rota | Acesso | Operação |
| --- | --- | --- |
| `POST /usuarios` | Público | Cadastrar leitor com nome, usuário e senha. |
| `POST /login` | Público | Receber usuário e senha em JSON e devolver o JWT e sua expiração. |
| `GET /usuarios/me` | Leitor ou admin | Consultar o perfil autenticado. |
| `GET /livros?busca=Assis` | Leitor ou admin | Listar os próprios livros, com busca opcional por título ou autor. |
| `GET /livros/{id}` | Proprietário | Consultar os detalhes de um livro. |
| `POST /livros` | Leitor ou admin | Cadastrar livro no próprio catálogo. |
| `PUT /livros/{id}` | Proprietário | Atualizar livro, status de leitura e nota. |
| `DELETE /livros/{id}` | Proprietário | Excluir livro do catálogo. |
| `GET /livros/estatisticas` | Leitor ou admin | Consultar totais de leitura e média das notas. |
| `GET /generos`, `GET /generos/{id}` | Leitor ou admin | Consultar gêneros. |
| `POST /generos`, `PUT /generos/{id}`, `DELETE /generos/{id}` | Admin | Manter os gêneros compartilhados. |

Envie `Authorization: Bearer <token>` nas rotas protegidas. O token vale por duas horas. Um livro de outra conta retorna `404`. O cadastro público sempre cria uma conta `LEITOR`.

## Postman

Importe [Biblioteca Virtual · POOW2](postman/Biblioteca-Virtual.postman_collection.json). Ajuste `baseUrl` se você usar outra porta e execute as pastas **Autenticação** e **Catálogo do leitor** na ordem. A coleção gera duas contas de teste e reutiliza automaticamente os tokens, o gênero e o livro retornados pela API.

Para demonstrar a API no vídeo, faça uma requisição sem token, cadastre um leitor, faça login, cadastre um livro, marque-o como lido e consulte as estatísticas. A coleção também verifica nota inválida, rota restrita ao administrador e isolamento entre leitores.

A pasta **Administração (opcional)** usa `adminUsuario` e `adminSenha` do ambiente local do Postman. Para habilitá-la, cadastre uma conta no banco de teste e defina seu perfil pelo PostgreSQL, substituindo `usuario_de_teste` pelo login criado:

```sql
UPDATE usuario SET permissao = 'ADMIN' WHERE usuario = 'usuario_de_teste';
```

## Dados da versão POOW1

Para migrar, configure `DB_URL` apontando para uma cópia do banco antigo e use `DB_FLYWAY_BASELINE=true` na primeira execução. O Flyway adota o esquema a partir da versão 0, preserva os registros existentes e adiciona as permissões. Se o banco legado contiver gêneros com nomes iguais que só diferem por maiúsculas e minúsculas, a criação do índice de unicidade pede que esses registros sejam revisados antes da migração. As contas antigas continuam autenticando com o hash legado. No primeiro login válido, senhas de até 72 bytes em UTF-8 são recodificadas com BCrypt.

## Testes

Configure `BIBLIOTECA_TEST_DB_URL` para um **banco PostgreSQL exclusivo de teste** e forneça `DB_USER`, `DB_PASSWORD` e `JWT_SECRET`. Execute `mvn verify`. A suíte de integração usa o banco configurado, aplica as migrations e cria dados de teste. O Maven pula essa suíte quando `BIBLIOTECA_TEST_DB_URL` está ausente.
