package com.example.api;

import com.example.config.ConfigReader;
import com.example.database.DatabaseHelper;
import io.qameta.allure.*;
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
@Feature("POST – Tạo dữ liệu mới")
public class PostTest {

    private static final Logger log = LogManager.getLogger(PostTest.class);

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = ConfigReader.get("api.base.url");
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @Test
    @Story("POST /posts – Tạo bài viết mới")
    @Description("""
            [VI] Gửi POST /posts với body JSON → Kiểm tra:
              - Status code = 201 (Created)
              - Response trả về id mới (không null)
              - title trong response khớp với request

            [EN] Send POST /posts with JSON body → Verify:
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
                    "title": "Bài viết tạo bởi Automation",
                    "body": "Nội dung test – RestAssured + TestNG",
                    "userId": 1
                }
                """;

        Response res = given()
                    .contentType(ContentType.JSON)
                    .body(body)
                    .log().body()
                .when()
                    .post("/posts")
                .then()
                    .log().body()
                    .statusCode(201)
                    .body("id",     notNullValue())
                    .body("title",  equalTo("Bài viết tạo bởi Automation"))
                    .body("userId", equalTo(1))
                    .extract().response();

        int newId = res.jsonPath().getInt("id");
        log.info("← Tạo thành công ID = {}", newId);
        DatabaseHelper.saveResult("POST /posts", "PASS", System.currentTimeMillis() - start);
        Assert.assertEquals(res.statusCode(), 201);
    }
}
