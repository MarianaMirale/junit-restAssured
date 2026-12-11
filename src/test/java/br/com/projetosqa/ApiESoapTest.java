package br.com.projetosqa;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ApiESoapTest {
    private static final String USUARIO_PATH = "/api/usuarios/1";
    private static final String SOAP_PATH = "/soap";
    private static final String SOAP_ACTION = "\"urn: saudacao\"";

    private static WireMockServer servidor;

    @BeforeAll
    static void iniciarServidor() {
        servidor = new WireMockServer(wireMockConfig().dynamicPort());
        servidor.start();
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = servidor.port();
    }

    @AfterAll
    static void pararServidor() {
        servidor.stop();
        RestAssured.reset();
    }

    @BeforeEach
    void limparConfiguracoesDoServidor() {
        servidor.resetAll();
    }

    @Test
    void deveConsultarUsuarioPorApiRest() {
        // Arrange
        configurarServicoRest();

        // Act
        Response resposta = given()
                .accept(ContentType.JSON)
                .when()
                .get(USUARIO_PATH);

        // Assert
        assertEquals(200, resposta.statusCode());
        assertEquals("{\"id\":1,\"nome\":\"Ada Lovelace\"}", resposta.asString());
    }

    private void configurarServicoRest() {
        servidor.stubFor(get(urlEqualTo(USUARIO_PATH))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"id\":1,\"nome\":\"Ada Lovelace\"}")));
    }

    @Test
    void deveEnviarRequisicaoSoap() {
        // Arrange
        configurarServicoSoap();

        // Act
        Response resposta = given()
                .contentType("text/xml; charset=UTF-8")
                .header("SOAPAction", SOAP_ACTION)
                .body(criarEnvelopeSoap())
                .when()
                .post(SOAP_PATH);

        // Assert
        resposta.then()
                .statusCode(200)
                .body(containsString("<m:mensagem>Olá, Ada!</m:mensagem>"));
    }

    private void configurarServicoSoap() {
        servidor.stubFor(post(urlEqualTo(SOAP_PATH))
                .withHeader("SOAPAction", equalTo(SOAP_ACTION))
                .withRequestBody(containing("<m:nome>Ada</m:nome>"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "text/xml; charset=UTF-8")
                        .withBody(criarRespostaSoap())));
    }

    private String criarEnvelopeSoap() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                + "<soap:Envelope xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\" "
                + "xmlns:m=\"urn: saudacao\">"
                + "<soap:Header/><soap:Body><m:ObterSaudacao>"
                + "<m:nome>Ada</m:nome>"
                + "</m:ObterSaudacao></soap:Body></soap:Envelope>";
    }

    private String criarRespostaSoap() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                + "<soap:Envelope xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\" "
                + "xmlns:m=\"urn: saudacao\">"
                + "<soap:Body><m:ObterSaudacaoResponse>"
                + "<m:mensagem>Olá, Ada!</m:mensagem>"
                + "</m:ObterSaudacaoResponse></soap:Body></soap:Envelope>";
    }
}
