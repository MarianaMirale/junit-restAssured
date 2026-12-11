package br.com.projetosqa;

import br.com.projetosqa.support.ApiCommands;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

public class ProductosTest {

    @BeforeAll
    static void login(){
        LoginTest.setup();
    }

    @AfterAll
    static void tearDown(){
        LoginTest.tearDown();
    }

    @Test
    public void criarProduto() {
        String id =
                given()
                        .body("{\"nome\": \"produto02\", \"preco\": \"110\", \"descricao\": \"produto 002\", \"quantidade\": \"102\"}")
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
                        .getString("_id")
                ;

        ApiCommands.deletarProduto(id);
    }

    @Test
    public void editarProduto(){

        String id = ApiCommands.criarProduto("produto04", "120", "produto 004", "103");

        given()
                .body("{\"nome\": \"produto05 editado\", \"preco\": \"130\", \"descricao\": \"produto 005 editado\", \"quantidade\": \"104\"}")
                .header("Authorization", "Bearer " + LoginTest.getToken())
                .contentType("application/json")
        .when()
                .put("/produtos/" + id)
        .then()
                .log().all()
                .statusCode(200)
                .body("message", is("Registro alterado com sucesso"));
                //.body("_id", is(id));
        System.out.println("Produto editado com sucesso: " + id)
        ;

      /*  given()
                .header("Authorization", "Bearer " + LoginTest.getToken())
        .when()
                .delete("/produtos/" + id)
        .then()
                .statusCode(200)
                .body("message", is("Registro excluído com sucesso"));*/

        ApiCommands.deletarProduto(id);

    }


}
