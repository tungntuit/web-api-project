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
@Feature("PUT")
public class PutTest {

    private static final Logger log = LogManager.getLogger(PutTest.class);

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = ConfigReader.get("api.base.url");
    }

    @Test
    @Story("PUT /posts/1 – Update existing post")
    @Description("""
            Send PUT /posts/1 with full JSON body → Verify:
              - Status code = 200
              - id = 1 (unchanged)
              - title in response = updated title sent in request
            """)
    @Severity(SeverityLevel.CRITICAL)
    public void testUpdatePost() {
        log.info("→ PUT /posts/1");
        long start = System.currentTimeMillis();

        String body = """
                {
                    "id": 1,
                    "title": "Updated title by Automation",
                    "body": "Updated body content via PUT",
                    "userId": 1
                }
                """;

        Response res = given()
                    .filter(new AllureRestAssured())   // capture request + response vào Allure
                    .contentType(ContentType.JSON)
                    .body(body)
                .when()
                    .put("/posts/1")
                .then()
                    .statusCode(200)
                    .body("id",    equalTo(1))
                    .body("title", equalTo("Updated title by Automation"))
                    .extract().response();

        log.info("← Updated ID = {}", res.jsonPath().getInt("id"));
        DatabaseHelper.saveResult("PUT /posts/1", "PASS", System.currentTimeMillis() - start);
        Assert.assertEquals(res.statusCode(), 200);
    }
}
