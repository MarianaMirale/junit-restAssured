package br.com.projetosqa;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.requestSpecification;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.specification.RequestSpecification;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.hamcrest.Matchers.*;

public class LoginTest {

    private static String token;
    public static RequestSpecification reqSpec;

    public static String getToken() {
        return token;
    }

    @BeforeAll
    public static void setup() {
        RestAssured.baseURI = "https://serverest.dev";

        RequestSpecBuilder reqBuilder= new RequestSpecBuilder();
        reqBuilder.log(LogDetail.ALL);
        reqSpec = reqBuilder.build();
        RestAssured.requestSpecification = reqSpec;
        

        given()
            .contentType("application/json")
            .body("{\"nome\": \"Maria\", \"email\": \"testemari@qa.com\", \"password\": \"123\", \"administrador\": \"true\"}")
        .when()
            .post("/usuarios")
        .then()
            .statusCode(201);

        String authorization =
        given()
            .contentType("application/json")
            .body("{\"email\": \"testemari@qa.com\", \"password\": \"123\"}")
        .when()
            .post("/login")
        .then()
            .statusCode(200)
            .extract()
            .jsonPath()
            .getString("authorization");

        token = authorization.replace("Bearer ", "");
    }

    @AfterAll 
    public static void tearDown() {

        String id =
        given()
            .header("Authorization", "Bearer " + token)
        .when()
            .get("/usuarios?nome=Maria")
        .then()
            .statusCode(200)    
            .extract()
            .jsonPath()
            .getString("usuarios[0]._id") 
            ;  


        given()
            .header("Authorization", "Bearer " + token)
        .when()
            .delete("/usuarios/" + id)
        .then()
            .statusCode(200)
            .body("message", is("Registro excluído com sucesso"));  
    }

    @Test
    public void criarUsuario() {
       String id =
        given()
            .body("{\"nome\": \"Maria2\", \"email\": \"testemari2@qa.com\", \"password\": \"123\", \"administrador\": \"true\"}")
            .header("Authorization", "Bearer " + token)
            .contentType("application/json")
        .when()
            .post("/usuarios")
        .then()
            .log().all()
            .statusCode(201)
            .body("message", is("Cadastro realizado com sucesso"))
            .body("_id", is(notNullValue()))
            .extract()
            .jsonPath()
            .getString("_id")            
            ;   

        given()
            .log().all()
            .header("Authorization", "Bearer " + token)
        .when()
            .delete("/usuarios/" + id)
        .then()
            .log().all()
            .statusCode(200)
            .body("message", is("Registro excluído com sucesso"));
    }

    @Test
    public void loginRealizadoCredenciaisValidas() {
        String authorization =
         given()
            .log().all()
            .body("{\"email\": \"testemari@qa.com\", \"password\": \"123\"}")
            .contentType("application/json")
        .when()
            .post("/login")
        .then()
            .log().all()
            .statusCode(200)
            .extract()
            .jsonPath()
            .getString("authorization");

        token = authorization.replace("Bearer ", "");
            System.out.println("Token: " + token);
    }

    @Test
    public void listarUsuariosComToken() {
        given()
            .header("Authorization", "Bearer " + token)
            .log().all()
        .when()
            .get("/usuarios")
        .then()
            .log().all()
            .statusCode(200);
    }
}

