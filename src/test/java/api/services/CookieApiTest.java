package api.services;

import io.restassured.response.Response;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class CookieApiTest {

    private String playerServiceBaseUri = "http://localhost:8080";
    private String wiremockBaseUri = "http://localhost:8089";

    @Test
    public void getCookieAndCheckStatusTest() {
        Response response = given()
                .baseUri(wiremockBaseUri)
                .get("/login")
                .then()
                .statusCode(200)
                .and()
                .extract()
                .response();

        given()
                .log().all()
                .baseUri(wiremockBaseUri)
                .cookie("SESSION", response.getCookie("SESSION"))
                .get("/profile")
                .then()
                .statusCode(200);
    }

    @Test
    public void cookieNegativeTest() {
        given()
                .log().all()
                .baseUri(wiremockBaseUri)
                .get("/profile")
                .then()
                .statusCode(401);

    }

}
