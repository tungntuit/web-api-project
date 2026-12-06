package com.example.api;

import com.example.config.ConfigReader;
import com.example.database.DatabaseHelper;
import io.qameta.allure.*;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Epic("API Testing – JSONPlaceholder")
@Feature("POST")
public class PostTest {

    private static final Logger log = LogManager.getLogger(PostTest.class);

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = ConfigReader.get("api.base.url");
    }

    @Test
    @Story("POST /posts – Create new post")
    @Description("""
            Send POST /posts with JSON body → Verify:
              - Status code = 201 (Created)
              - Response contains a new id (not null)
              - title in response matches the request
            """)
    @Severity(SeverityLevel.CRITICAL)
    public void testCreatePost() {
        log.info("→ POST /posts");
        long start = System.currentTimeMillis();

        String body = """
                {
                    "title": "Post created by Automation",
                    "body": "Test content – RestAssured + TestNG",
                    "userId": 1
                }
                """;

        Response res = given()
                    .filter(new AllureRestAssured())   // capture request + response vào Allure
                    .contentType(ContentType.JSON)
                    .body(body)
                .when()
                    .post("/posts")
                .then()
                    .statusCode(201)
                    .body("id",     notNullValue())
                    .body("title",  equalTo("Post created by Automation"))
                    .body("userId", equalTo(1))
                    .extract().response();

        log.info("← Created with ID = {}", res.jsonPath().getInt("id"));
        DatabaseHelper.saveResult("POST /posts", "PASS", System.currentTimeMillis() - start);
        Assert.assertEquals(res.statusCode(), 201);
    }
}
