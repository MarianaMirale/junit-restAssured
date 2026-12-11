# junit-restAssured

Projeto de testes automatizados com Java 8+, JUnit 5 e REST Assured. Os exemplos usam WireMock para simular os serviços localmente, sem depender de APIs externas.

## Pre-requisitos

- JDK 8 ou superior
- Maven 3.6.3 ou superior

## Executar os testes

Na pasta do projeto, execute:

```powershell
mvn test
```

## Exemplos

Os testes estão em `src/test/java/br/com/projetosqa/ApiESoapTest.java`:

- `deveConsultarUsuarioPorApiRest`: faz um GET e valida o status e os campos de uma resposta JSON.
- `deveEnviarRequisicaoSoap`: envia um envelope SOAP XML via POST e valida a resposta.
