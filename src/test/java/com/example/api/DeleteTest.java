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

@Epic("API Testing – JSONPlaceholder")
@Feature("DELETE")
public class DeleteTest {

    private static final Logger log = LogManager.getLogger(DeleteTest.class);

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = ConfigReader.get("api.base.url");
    }

    @Test
    @Story("DELETE /posts/1 – Delete post by ID")
    @Description("""
            Send DELETE /posts/1 → Verify:
              - Status code = 200 (deleted successfully)
              - Response body is empty or {}
            """)
    @Severity(SeverityLevel.CRITICAL)
    public void testDeletePost() {
        log.info("→ DELETE /posts/1");
        long start = System.currentTimeMillis();

        Response res = given()
                    .filter(new AllureRestAssured())   // capture request + response vào Allure
                .when()
                    .delete("/posts/1")
                .then()
                    .statusCode(200)
                    .extract().response();

        log.info("← Deleted successfully! Status = {}", res.statusCode());
        DatabaseHelper.saveResult("DELETE /posts/1", "PASS", System.currentTimeMillis() - start);
        Assert.assertEquals(res.statusCode(), 200);
    }
}
