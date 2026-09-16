# Ficha de Emergência — API Java

Este projeto começou como uma aplicação de terminal para preencher uma ficha de emergência. A versão atual usa **Java 21 e Spring Boot 3.5** para cadastrar, consultar, atualizar e excluir fichas por uma API REST, mantendo a opção de gerar a ficha em texto.

O objetivo é praticar desenvolvimento backend: contratos HTTP, validação, persistência com JPA e testes de integração. O código original está em [`legacy/src/emergencia`](legacy/src/emergencia).

## O que está implementado

- Cadastro de nome, tipo sanguíneo, alergias, doenças, medicamentos, observações e contatos de emergência.
- Consulta por ID e listagem paginada.
- Atualização completa e exclusão de uma ficha.
- Exportação em texto com acentos e os dados cadastrados.
- Validação de campos, listas e contatos; respostas de erro no formato Problem Details.
- Banco H2 em arquivo: os registros permanecem após reiniciar a aplicação.
- Testes de integração com JUnit 5, MockMvc e banco H2 isolado.

**Escopo:** projeto de estudo, sem autenticação e sem implantação em nuvem. Use somente dados fictícios. A aplicação escuta em `127.0.0.1` por padrão; não está preparada para exposição pública nem para uso clínico com dados reais.

## Executar

Pré-requisito: **JDK 21**, com `JAVA_HOME` configurado. O Maven Wrapper baixa o Maven na primeira execução, então é necessário acesso à internet. Não é preciso instalar um banco separado.

```powershell
# Windows / PowerShell, na pasta do projeto
.\mvnw.cmd spring-boot:run
```

```bash
# Linux / macOS
sh mvnw spring-boot:run
```

A API fica em `http://localhost:8080/api/fichas`. A raiz `/` não possui interface gráfica. Para encerrar, use `Ctrl+C`.

## Experimentar a API

Todos os dados do exemplo são fictícios. Em outro terminal PowerShell:

```powershell
$base = 'http://localhost:8080/api/fichas'
$corpo = Get-Content -Raw -Encoding UTF8 examples/ficha.json
$ficha = Invoke-RestMethod -Method Post -Uri $base `
    -ContentType 'application/json; charset=utf-8' `
    -Body ([System.Text.Encoding]::UTF8.GetBytes($corpo))
$ficha

# Consultar, listar e exportar
Invoke-RestMethod "$base/$($ficha.id)"
Invoke-RestMethod "$base`?pagina=0&tamanho=10"
Invoke-RestMethod "$base/$($ficha.id)/texto"

# Excluir apenas o registro fictício criado acima
Invoke-RestMethod -Method Delete -Uri "$base/$($ficha.id)"
```

Com cURL, o cadastro equivalente é:

```bash
curl -i -X POST http://localhost:8080/api/fichas \
  -H "Content-Type: application/json" \
  --data-binary @examples/ficha.json
```

### Endpoints

| Método | Caminho | Retorno de sucesso |
| --- | --- | --- |
| POST | `/api/fichas` | `201`, ficha criada e cabeçalho `Location` |
| GET | `/api/fichas?pagina=0&tamanho=10` | `200`, página de fichas |
| GET | `/api/fichas/{id}` | `200`, ficha em JSON |
| PUT | `/api/fichas/{id}` | `200`, ficha atualizada |
| DELETE | `/api/fichas/{id}` | `204`, sem corpo |
| GET | `/api/fichas/{id}/texto` | `200`, texto em UTF-8 |

Os IDs são UUIDs. A página começa em `0`; `tamanho` aceita de `1` a `100`. A listagem usa os campos `itens`, `pagina`, `tamanho`, `totalItens` e `totalPaginas`, ordenados por data de criação e ID.

O `PUT` substitui os dados da ficha: envie o mesmo conjunto de campos do cadastro. O ID e a data de criação são preservados. Envie listas vazias (`[]`) quando não houver itens; listas ausentes ou nulas são rejeitadas. Lista vazia significa informação não preenchida, e não uma conclusão clínica sobre a pessoa.

### Regras de entrada

- `nome`: obrigatório, até 150 caracteres.
- `tipoSanguineo`: `A+`, `A-`, `B+`, `B-`, `AB+`, `AB-`, `O+`, `O-` ou `NAO_INFORMADO`.
- `alergias`, `doencas` e `medicamentos`: até 30 itens por lista; cada item deve ter texto e até 150 caracteres.
- `observacoes`: opcional, até 2.000 caracteres.
- `contatos`: até 10; cada contato exige nome e telefone. O telefone aceita de 8 a 15 dígitos, espaços, parênteses, hífen e `+` inicial, com até 25 caracteres ao todo. Essa validação confere o formato, não a existência do número.
- Campos JSON desconhecidos são rejeitados para evitar erros de digitação silenciosos.

Entradas inválidas retornam `400`. IDs válidos sem registro retornam `404`. Erros usam `application/problem+json`; erros de validação incluem uma lista `erros` com `campo` e `mensagem`, sem repetir os dados enviados.

## Organização

```text
src/main/java/br/com/kaiksouza/emergencia/
├── EmergenciaApplication.java
├── config/ApiExceptionHandler.java
└── ficha/
    ├── FichaController.java       # Contratos HTTP e validação
    ├── FichaService.java          # Operações e transações
    ├── FichaRepository.java       # Acesso ao banco via Spring Data JPA
    ├── Ficha.java / Contato.java  # Modelo persistido
    └── FichaRequest.java / FichaResponse.java
```

O controller não acessa o banco diretamente. O service delimita as transações, e DTOs separam o JSON das entidades JPA. As coleções são convertidas para resposta dentro da transação, com `open-in-view` desativado.

O banco local é criado em `data/` e não entra no Git. Nos testes, o perfil `test` usa um banco em memória separado. A criação automática de tabelas com `ddl-auto: update` é uma simplificação para estudo; uma versão para produção precisaria de migrações versionadas.

## Testar e gerar o JAR

```powershell
.\mvnw.cmd verify
java -jar target/emergencia-api-1.0.0.jar
```

No Linux/macOS, use `sh mvnw verify`. Os testes percorrem os endpoints HTTP com MockMvc, passando pelo serviço e pelo banco, sem depender de um servidor externo. Cobrem o ciclo de cadastro/consulta/edição/exclusão, paginação, exportação, dados inválidos, contatos, parâmetros incorretos e registros inexistentes.

## Próximos passos

- Autenticação e autorização por proprietário da ficha.
- PostgreSQL e migrações de banco.
- Documentação OpenAPI e controle de alterações simultâneas.
- Estudar uma implantação em nuvem após implementar os controles de segurança necessários.

Esses itens são planos de evolução, não funcionalidades da versão atual.

## Versão original de terminal

```powershell
javac -encoding UTF-8 -d target/legacy legacy/src/emergencia/*.java
java -cp target/legacy emergencia.SistemaEmergencia
```

## Referências

- [Spring: Building a RESTful Web Service](https://spring.io/guides/gs/rest-service/)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- [Spring Boot — Validation](https://docs.spring.io/spring-boot/3.5/reference/io/validation.html)
