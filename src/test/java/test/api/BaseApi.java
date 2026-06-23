package test.api;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import test.config.ConfigReader;

public class BaseApi {

    public static RequestSpecification given() {
        return RestAssured.given()
                .baseUri(ConfigReader.get("api.base.url"))
                .contentType(ContentType.JSON)
                .filter(new AllureRestAssured());
    }

    public static Response get(String path) {
        return given().get(path);
    }

    public static Response post(String path, Object body) {
        return given().body(body).post(path);
    }

    public static Response put(String path, Object body) {
        return given().body(body).put(path);
    }

    public static Response delete(String path) {
        return given().delete(path);
    }

    public static Response patch(String path, Object body) {
        return given().body(body).patch(path);
    }

    public static RequestSpecification withToken(String token) {
        return given().header("Authorization", "Bearer " + token);
    }

    // withAuth — for cases where the auth value is already fully formed (e.g. "Basic xxxx" from CSV)
    public static RequestSpecification withAuth(String auth) {
        return given().header("Authorization", auth);
    }
}
