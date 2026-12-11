package br.com.projetosqa;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static io.restassured.RestAssured.*;
import org.junit.jupiter.api.Test;

import io.restassured.RestAssured;
import io.restassured.http.Method;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;

public class UsuarioTest {
    @Test 
    public void getUsuarios() {
        Response response = RestAssured.request(Method.GET, "https://serverest.dev/usuarios");
        ValidatableResponse validacao = response.then();
        //validacao.statusCode(   200);  
        assertEquals(200, response.getStatusCode());
        validacao.body("quantidade", notNullValue());
        validacao.body("usuarios[0].nome", notNullValue());
        System.out.println(response.getBody().asString());
    }

    @Test 
    public void getUsuarioOutraFormaGet(){
        given()
        .when()
            .get("https://serverest.dev/usuarios")
        .then()
            .statusCode(200);
    }

    @Test 
    public void hamcrestMatchers(){
        given()
        .when()
            .get("https://serverest.dev/usuarios")
        .then()
            .statusCode(200)
           .body("quantidade", notNullValue())
            .body("usuarios[0].nome", notNullValue())
            .body("quantidade", greaterThan(0))
            ;
    }

}


