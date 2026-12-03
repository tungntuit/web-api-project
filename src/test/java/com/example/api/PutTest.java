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
@Feature("PUT – Cập nhật dữ liệu")
public class PutTest {

    private static final Logger log = LogManager.getLogger(PutTest.class);

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = ConfigReader.get("api.base.url");
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @Test
    @Story("PUT /posts/1 – Cập nhật toàn bộ bài viết")
    @Description("""
            [VI] Gửi PUT /posts/1 với body JSON đầy đủ → Kiểm tra:
              - Status code = 200
              - id = 1 (không đổi)
              - title trong response = title mới vừa gửi

            [EN] Send PUT /posts/1 with full JSON body → Verify:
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
                    "title": "Tiêu đề đã được cập nhật – Updated",
                    "body": "Nội dung mới sau khi PUT",
                    "userId": 1
                }
                """;

        Response res = given()
                    .contentType(ContentType.JSON)
                    .body(body)
                    .log().body()
                .when()
                    .put("/posts/1")
                .then()
                    .log().body()
                    .statusCode(200)
                    .body("id",    equalTo(1))
                    .body("title", equalTo("Tiêu đề đã được cập nhật – Updated"))
                    .extract().response();

        log.info("← Cập nhật thành công ID = {}", res.jsonPath().getInt("id"));
        DatabaseHelper.saveResult("PUT /posts/1", "PASS", System.currentTimeMillis() - start);
        Assert.assertEquals(res.statusCode(), 200);
    }
}
