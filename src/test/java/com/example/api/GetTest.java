package com.example.api;

import com.example.config.ConfigReader;
import com.example.database.DatabaseHelper;
import io.qameta.allure.*;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Epic("API Testing – JSONPlaceholder")
@Feature("GET")
public class GetTest {

    private static final Logger log = LogManager.getLogger(GetTest.class);

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = ConfigReader.get("api.base.url");
    }

    @Test
    @Story("GET /posts/1 – Retrieve post by ID")
    @Description("""
            Send GET /posts/1 → Verify:
              - Status code = 200
              - id = 1
              - userId, title, body are not empty
            """)
    @Severity(SeverityLevel.CRITICAL)
    public void testGetPostById() {
        log.info("→ GET /posts/1");
        long start = System.currentTimeMillis();

        Response res = given()
                    .filter(new AllureRestAssured())   // capture request + response vào Allure
                    .header("Content-Type", "application/json")
                .when()
                    .get("/posts/1")
                .then()
                    .statusCode(200)
                    .body("id",     equalTo(1))
                    .body("userId", notNullValue())
                    .body("title",  not(emptyString()))
                    .body("body",   not(emptyString()))
                    .extract().response();

        log.info("← Status: {} | Time: {}ms", res.statusCode(), res.time());
        DatabaseHelper.saveResult("GET /posts/1", "PASS", System.currentTimeMillis() - start);
        Assert.assertEquals(res.statusCode(), 200);
    }

    @Test
    @Story("GET /posts – Retrieve all posts")
    @Description("""
            Send GET /posts → Verify:
              - Status code = 200
              - List has more than 0 items
            """)
    @Severity(SeverityLevel.NORMAL)
    public void testGetAllPosts() {
        log.info("→ GET /posts");
        long start = System.currentTimeMillis();

        Response res = given()
                    .filter(new AllureRestAssured())
                    .header("Content-Type", "application/json")
                .when()
                    .get("/posts")
                .then()
                    .statusCode(200)
                    .body("size()", greaterThan(0))
                    .extract().response();

        log.info("← {} posts returned", res.jsonPath().getList("$").size());
        DatabaseHelper.saveResult("GET /posts", "PASS", System.currentTimeMillis() - start);
        Assert.assertEquals(res.statusCode(), 200);
    }
}
