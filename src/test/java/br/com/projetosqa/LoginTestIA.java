package br.com.projetosqa;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.anEmptyMap;
import static org.hamcrest.Matchers.blankOrNullString;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

@Tag("integration")
public class LoginTestIA {
    private static final String BASE_URI = "https://serverest.dev";
    private static final String SENHA_VALIDA = "Senha-de-teste-123";

    private String email;
    private String idUsuario;

    @BeforeEach
    void criarUsuarioDeTeste() {
        email = "login-" + UUID.randomUUID() + "@example.com";

        Map<String, Object> novoUsuario = new HashMap<String, Object>();
        novoUsuario.put("nome", "Usuario de teste");
        novoUsuario.put("email", email);
        novoUsuario.put("password", SENHA_VALIDA);
        novoUsuario.put("administrador", "false");

        Response resposta = given()
                .baseUri(BASE_URI)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(novoUsuario)
                .when()
                .post("/usuarios");

        assertEquals(201, resposta.statusCode(), resposta.asString());
        idUsuario = resposta.jsonPath().getString("_id");
        assertNotNull(idUsuario, "A API deve retornar o ID do usuario criado.");
    }

    @AfterEach
    void excluirUsuarioDeTeste() {
        if (idUsuario == null) {
            return;
        }

        Response resposta = given()
                .baseUri(BASE_URI)
                .when()
                .delete("/usuarios/{id}", idUsuario);

        assertEquals(200, resposta.statusCode(), resposta.asString());
        idUsuario = null;
    }

    @Test
    void deveAutenticarUsuarioComCredenciaisValidas() {
        Response resposta = realizarLogin(criarCredenciais(email, SENHA_VALIDA));

        resposta.then()
                .statusCode(200)
                .body("message", equalTo("Login realizado com sucesso"))
                .body("authorization", not(blankOrNullString()));
    }

    @Test
    void deveRecusarLoginComSenhaIncorreta() {
        Response resposta = realizarLogin(criarCredenciais(email, "senha-incorreta"));

        resposta.then()
                .statusCode(401)
                .body("message", containsString("inválidos"));
        assertNull(resposta.jsonPath().getString("authorization"));
    }

    @Test
    void deveRecusarLoginQuandoSenhaNaoForInformada() {
        Map<String, String> credenciais = new HashMap<String, String>();
        credenciais.put("email", email);

        Response resposta = realizarLogin(credenciais);

        resposta.then()
                .statusCode(400)
                .body("password", equalTo("password é obrigatório"));
        assertNull(resposta.jsonPath().getString("authorization"));
    }

    @Test
    void deveRecusarLoginComEmailESenhaVazios() {
        Response resposta = realizarLogin(criarCredenciais("", ""));

        resposta.then()
                .statusCode(400)
                .body("$", not(anEmptyMap()));
        assertNull(resposta.jsonPath().getString("authorization"));
    }

    private Response realizarLogin(Map<String, String> credenciais) {
        return given()
                .baseUri(BASE_URI)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(credenciais)
                .when()
                .post("/login");
    }

    private Map<String, String> criarCredenciais(String email, String senha) {
        Map<String, String> credenciais = new HashMap<String, String>();
        credenciais.put("email", email);
        credenciais.put("password", senha);
        return credenciais;
    }
}
