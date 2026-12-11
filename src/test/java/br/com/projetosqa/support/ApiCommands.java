package br.com.projetosqa.support;

import br.com.projetosqa.LoginTest;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

public final class ApiCommands {
    public ApiCommands() {
    }

    public static String criarProduto(String produtoNome, String produtoPreco, String produtoDescricao, String produtoQuantidade) {
        String id =
                given()
                        .body("{\"nome\": \"" + produtoNome + "\", \"preco\": \"" + produtoPreco + "\", \"descricao\": \"" + produtoDescricao + "\", \"quantidade\": \"" + produtoQuantidade + "\"}")
                        .header("Authorization", "Bearer " + LoginTest.getToken())
                        .contentType("application/json")
                        .when()
                        .post("/produtos")
                        .then()
                        .log().all()
                        .statusCode(201)
                        .body("message", is("Cadastro realizado com sucesso"))
                        .body("_id", is(notNullValue()))
                        .extract()
                        .jsonPath()
                        .getString("_id");
        return id;
    }

    public static void deletarProduto(String id) {
        given()
                .header("Authorization", "Bearer " + LoginTest.getToken())
                .when()
                .delete("/produtos/" + id)
                .then()
                .statusCode(200)
                .body("message", is("Registro excluído com sucesso"));

    }
}
