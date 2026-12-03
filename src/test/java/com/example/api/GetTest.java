package com.example.api;

import com.example.config.ConfigReader;
import com.example.database.DatabaseHelper;
import io.qameta.allure.*;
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
@Feature("GET – Lấy dữ liệu")
public class GetTest {

    private static final Logger log = LogManager.getLogger(GetTest.class);

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = ConfigReader.get("api.base.url");
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @Test
    @Story("GET /posts/1 – Lấy 1 bài viết theo ID")
    @Description("""
            [VI] Gửi GET /posts/1 → Kiểm tra:
              - Status code = 200
              - id = 1
              - userId, title, body không rỗng

            [EN] Send GET /posts/1 → Verify:
              - Status code = 200
              - id = 1
              - userId, title, body are not empty
            """)
    @Severity(SeverityLevel.CRITICAL)
    public void testGetPostById() {
        log.info("→ GET /posts/1");
        long start = System.currentTimeMillis();

        Response res = given()
                    .header("Content-Type", "application/json")
                    .log().uri()
                .when()
                    .get("/posts/1")
                .then()
                    .log().status()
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
    @Story("GET /posts – Lấy toàn bộ danh sách bài viết")
    @Description("""
            [VI] Gửi GET /posts → Kiểm tra:
              - Status code = 200
              - Danh sách có nhiều hơn 0 phần tử

            [EN] Send GET /posts → Verify:
              - Status code = 200
              - List has more than 0 items
            """)
    @Severity(SeverityLevel.NORMAL)
    public void testGetAllPosts() {
        log.info("→ GET /posts");
        long start = System.currentTimeMillis();

        Response res = given()
                    .header("Content-Type", "application/json")
                .when()
                    .get("/posts")
                .then()
                    .statusCode(200)
                    .body("size()", greaterThan(0))
                    .extract().response();

        int count = res.jsonPath().getList("$").size();
        log.info("← Trả về {} bài viết", count);
        DatabaseHelper.saveResult("GET /posts", "PASS", System.currentTimeMillis() - start);
        Assert.assertEquals(res.statusCode(), 200);
    }
}
