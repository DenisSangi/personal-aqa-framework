package api.services;

import io.restassured.config.DecoderConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class CacheApiTest {

    private String wiremockBaseUri = "http://localhost:8089";
    private String okStubId;
    private String notModifiedStubId;

    @BeforeClass
    public void postAMockAndSaveItsId() {
        okStubId = given()
                .baseUri(wiremockBaseUri)
                .contentType("application/json")
                .body("""
                        {"priority":5,"request":{"method":"GET","url":"/ck2/item"},"response":{"status":200,"headers":{"ETag":"\\"v1\\"","Cache-Control":"max-age=60","Content-Type":"application/json"},"body":"{\\"v\\":1}"}}
                        """)
                .post("/__admin/mappings")
                .then()
                .statusCode(201)
                .extract().jsonPath().getString("id");

        notModifiedStubId = given()
                .baseUri(wiremockBaseUri)
                .contentType("application/json")
                .body("""
                        {"priority":1,"request":{"method":"GET","url":"/ck2/item", "headers":{"If-None-Match":{"equalTo":"\\"v1\\""}}},"response":{"status":304,"headers":{"ETag":"\\"v1\\"","Cache-Control":"max-age=60","Content-Type":"application/json"}}}
                        """)
                .post("/__admin/mappings")
                .then()
                .statusCode(201)
                .extract().jsonPath().getString("id");
    }

    @AfterClass
    public void cleaningWiremockMappings() {
        given()
                .baseUri(wiremockBaseUri)
                .delete("/__admin/mappings/{id}", okStubId)
                .then()
                .statusCode(200);

        given()
                .baseUri(wiremockBaseUri)
                .delete("/__admin/mappings/{id}", notModifiedStubId)
                .then()
                .statusCode(200);
    }

    @Test
    public void senNoCacheRequestAndExamineETagTest() {
        Response response = given()
                .baseUri(wiremockBaseUri)
                .config(RestAssuredConfig.config().decoderConfig(DecoderConfig.decoderConfig().noContentDecoders()))
                .get("/ck2/item")
                .then()
                .statusCode(200)
                .and()
                .extract().response();

        Assert.assertEquals(response.getHeader("ETag"), "\"v1\"");
    }

    @Test
    public void sendCacheRequestAndExamineETagTest() {
        String eTag = given()
                .baseUri(wiremockBaseUri)
                .config(RestAssuredConfig.config().decoderConfig(DecoderConfig.decoderConfig().noContentDecoders()))
                .get("/ck2/item")
                .then()
                .statusCode(200)
                .and()
                .extract().response().getHeader("ETag");

        Response response = given()
                .baseUri(wiremockBaseUri)
                .config(RestAssuredConfig.config().decoderConfig(DecoderConfig.decoderConfig().noContentDecoders()))
                .header("If-None-Match", eTag)
                .get("/ck2/item")
                .then()
                .statusCode(304)
                .and()
                .extract().response();

        Assert.assertEquals(response.getBody().asString(), "");
    }

    @Test
    public void sendCacheNegativeTest() {
        String eTag = given()
                .baseUri(wiremockBaseUri)
                .config(RestAssuredConfig.config().decoderConfig(DecoderConfig.decoderConfig().noContentDecoders()))
                .get("/ck2/item")
                .then()
                .statusCode(200)
                .and()
                .extract().response().getHeader("ETag");

        Response response = given()
                .baseUri(wiremockBaseUri)
                .config(RestAssuredConfig.config().decoderConfig(DecoderConfig.decoderConfig().noContentDecoders()))
                .header("If-None-Match", eTag + "1")
                .get("/ck2/item")
                .then()
                .statusCode(200)
                .and()
                .extract().response();

        Assert.assertEquals(response.getBody().asString(), "{\"v\":1}");
    }
}
