Feature: Login de usuario na ServeRest
  Como usuario cadastrado
  Quero autenticar minhas credenciais
  Para obter autorizacao de acesso

  Scenario: Login realizado com credenciais validas
    Given que existe um usuario de teste cadastrado com credenciais validas
    When envio uma requisicao POST para "/login" com o email e a senha desse usuario
    Then a resposta deve ter status 200
    And o corpo deve informar "Login realizado com sucesso"
    And o campo "authorization" deve conter um token nao vazio

  Scenario: Login recusado quando a senha esta incorreta
    Given que existe um usuario de teste cadastrado
    When envio uma requisicao POST para "/login" com o email cadastrado e uma senha incorreta
    Then a resposta deve ter status 401
    And a resposta deve informar que o email e/ou a senha sao invalidos
    And a resposta nao deve conter um token de autorizacao

  Scenario: Login recusado quando a senha nao e informada
    Given que tenho o email de um usuario cadastrado
    When envio uma requisicao POST para "/login" informando o email e omitindo a senha
    Then a resposta deve ter status 400
    And a resposta deve indicar que o campo "password" e obrigatorio
    And a resposta nao deve conter um token de autorizacao

  Scenario: Login com email e senha vazios
    Given que nao informo nenhum caractere no email nem na senha
    When envio uma requisicao POST para "/login" com email e senha vazios
    Then a resposta deve ter status 400
    And a resposta deve indicar que os dados de login sao invalidos
    And a resposta nao deve conter um token de autorizacao
