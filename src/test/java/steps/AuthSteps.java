
package steps;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.cucumber.java.en.*;
import utils.ConfigReader;
import utils.PasswordEncryptor;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.*;

public class AuthSteps {
    private Response response;
    private static String accessToken;

    // ✅ Configuración base
    @Given("que configuro los headers y body para la autenticación")
    public void configurarHeadersYBody() {
        RestAssured.baseURI = ConfigReader.getProperty("base.url");
        System.out.println("Base URL configurada: " + RestAssured.baseURI);
    }

    // ✅ Autenticación con logs
    @When("hago un POST al endpoint {string}")
    public void hagoPostAlEndpoint(String endpoint) {
        String fullUrl = RestAssured.baseURI + endpoint;
        System.out.println("Base URI: " + RestAssured.baseURI);
        System.out.println("Endpoint: " + endpoint);
        System.out.println("URL completa para autenticación: " + fullUrl);
        System.out.println("Headers:");
        System.out.println("Authorization: Basic " + ConfigReader.getProperty("auth.basic"));
        System.out.println("Content-Type: application/x-www-form-urlencoded");

        response = RestAssured
                .given()
                .log().all()
                .header("Content-Type", "application/x-www-form-urlencoded")
                .header("Authorization", "Basic " + ConfigReader.getProperty("auth.basic"))
                .formParam("grant_type", "client_credentials")
                .formParam("scope", "token:application")
                .post(endpoint);

        System.out.println("Status Code autenticación: " + response.getStatusCode());
        System.out.println("Response autenticación: " + response.asString());
    }

    @Then("el status code debe ser {int}")
    public void validarStatusCode(int statusCode) {
        response.then().statusCode(statusCode);
    }

    @Then("el response debe contener {string}")
    public void validarResponseContiene(String key) {
        response.then().body(key, notNullValue());
        accessToken = response.jsonPath().getString("access_token");
        System.out.println("Access Token capturado: " + accessToken);
    }

    // ✅ Afiliación Plin con alias y logs
    @When("hago un POST al endpoint de afiliación Plin con origen {string}, tipo {string} y valor {string}")
    public void hagoPostAfiliacionPlin(String origin, String type, String value) {
        String correlationId = String.valueOf(System.currentTimeMillis());
        String body = String.format("{ \"origin\": \"%s\", \"destination\": { \"type\": \"%s\", \"value\": \"%s\" } }", origin, type, value);

        String endpoint = "/whp-affiliation/v1/whp-affiliation/start-form";
        String fullUrl = RestAssured.baseURI + endpoint;

        System.out.println("Base URI: " + RestAssured.baseURI);
        System.out.println("Endpoint: " + endpoint);
        System.out.println("URL completa para Plin: " + fullUrl);
        System.out.println("Headers:");
        System.out.println("Authorization: Bearer " + accessToken);
        System.out.println("Ocp-Apim-Subscription-Key: " + ConfigReader.getProperty("subscription.key"));
        System.out.println("X-Correlation-Id: " + correlationId);
        System.out.println("Body: " + body);

        response = RestAssured
                .given()
                .log().all()
                .header("Authorization", "Bearer " + accessToken)
                .header("Content-Type", "application/json")
                .header("Ocp-Apim-Subscription-Key", ConfigReader.getProperty("subscription.key"))
                .header("X-Correlation-Id", correlationId)
                .header("Cookie", "_cf_bm=HDww7Babbg9X3Oz3IU34")
                .body(body)
                .post(endpoint);

        System.out.println("Status Code afiliación: " + response.getStatusCode());
        System.out.println("Response afiliación: " + response.asString());
    }

    // ✅ Afiliación Plin con logs (tipo fijo PHONE)
    @When("hago un POST al endpoint de billetera plin con cel origen {string} y valor de cel destino {string}")
    public void hagoPostBilleteraPlin(String origin, String value) {
        String body = String.format("{ \"origin\": \"%s\", \"destination\": { \"type\": \"PHONE\", \"value\": \"%s\" } }", origin, value);

        String endpoint = "/whp-affiliation/v1/whp-affiliation/start-form";
        String fullUrl = RestAssured.baseURI + endpoint;

        System.out.println("Base URI: " + RestAssured.baseURI);
        System.out.println("Endpoint: " + endpoint);
        System.out.println("URL completa para Plin: " + fullUrl);
        System.out.println("Headers:");
        System.out.println("Authorization: Bearer " + accessToken);
        System.out.println("Ocp-Apim-Subscription-Key: " + ConfigReader.getProperty("subscription.key"));
        System.out.println("Body: " + body);

        response = RestAssured
                .given()
                .log().all()
                .header("Authorization", "Bearer " + accessToken)
                .header("Content-Type", "application/json")
                .header("Ocp-Apim-Subscription-Key", ConfigReader.getProperty("subscription.key"))
                .header("Cookie", "_cf_bm=HDww7Babbg9X3Oz3IU34")
                .body(body)
                .post(endpoint);

        System.out.println("Status Code Plin: " + response.getStatusCode());
        System.out.println("Response Plin: " + response.asString());
    }

    @Then("imprimo y capturo el response completo")
    public void imprimirYCapturarResponse() {
        System.out.println("Response completo: " + response.asString());

        String minAmount = response.jsonPath().getString("minAmount");
        String maxAmount = response.jsonPath().getString("maxAmount");
        String phoneFinal = response.jsonPath().getString("phoneFinal");

        System.out.println("minAmount: " + minAmount);
        System.out.println("maxAmount: " + maxAmount);
        System.out.println("phoneFinal: " + phoneFinal);

        List<String> codes = response.jsonPath().getList("directories.code");
        System.out.println("Códigos de directorios: " + codes);

        List<Map<String, Object>> directories = response.jsonPath().getList("directories");
        for (Map<String, Object> dir : directories) {
            System.out.println("Directorio: " + dir.get("directory") +
                    ", Código: " + dir.get("code") +
                    ", Nombre: " + dir.get("firstName") + " " + dir.get("lastName") +
                    ", minAmount: " + dir.get("minAmount"));
        }
    }

    // ✅ Transferencia Plin con encriptación
    @When("hago un POST al endpoint de transferencia Plin con origen {string}, destino {string}, nombre {string}, apellido {string}, monto {int} y pin {string}")
    public void hagoPostTransferenciaPlin(String origen, String destino, String firstName, String lastName, int amount, String pinClaro) {
        String correlationId = UUID.randomUUID().toString();
        String encryptedPin = PasswordEncryptor.encrypt(pinClaro);

        String body = String.format(
                "{ \"phoneOrigin\": \"%s\", " +
                        "\"destinationInformation\": { \"firstName\": \"%s\", \"lastName\": \"%s\", \"phoneFinal\": \"%s\" }, " +
                        "\"pin\": \"%s\", \"amount\": %d, \"code\": \"PLIN\" }",
                origen, firstName, lastName, destino, encryptedPin, amount
        );

        String endpoint = "/whp-transfers/v1/whp-transfers/exec-transfer";
        String fullUrlTransfer = RestAssured.baseURI + endpoint;

        System.out.println("Base URI: " + RestAssured.baseURI);
        System.out.println("Endpoint: " + endpoint);
        System.out.println("URL completa para transfer: " + fullUrlTransfer);
        System.out.println("Headers:");
        System.out.println("Authorization: Bearer " + accessToken);
        System.out.println("Ocp-Apim-Subscription-Key: " + ConfigReader.getProperty("subscription.key"));
        System.out.println("x-Correlation-Id: " + correlationId);
        System.out.println("Body: " + body);

        response = RestAssured
                .given()
                .log().all()
                .header("Authorization", "Bearer " + accessToken)
                .header("Content-Type", "application/json")
                .header("Ocp-Apim-Subscription-Key", ConfigReader.getProperty("subscription.key"))
                .header("x-Correlation-Id", correlationId)
                .body(body)
                .post(endpoint);

        System.out.println("Status Code transferencia: " + response.getStatusCode());
        System.out.println("Response transferencia: " + response.asString());
    }

    @And("imprimo el response de la transferencia")
    public void imprimirResponseTransferencia() {
        System.out.println("Response transferencia: " + response.asString());
    }

    // ✅ Test encriptación PIN
    @Given("pruebo la encriptación del pin {string}")
    public void probarEncriptacion(String pinClaro) {
        System.out.println(">>> Ejecutando step: pruebo la encriptación del pin");
        String encryptedPin = PasswordEncryptor.encrypt(pinClaro);
        System.out.println("PIN en claro: " + pinClaro);
        System.out.println("PIN encriptado: " + encryptedPin);
        System.out.println(">>> Step completado");
    }
}
