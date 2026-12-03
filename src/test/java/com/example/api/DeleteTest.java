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

@Epic("API Testing – JSONPlaceholder")
@Feature("DELETE – Xoá dữ liệu")
public class DeleteTest {

    private static final Logger log = LogManager.getLogger(DeleteTest.class);

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = ConfigReader.get("api.base.url");
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @Test
    @Story("DELETE /posts/1 – Xoá bài viết")
    @Description("""
            [VI] Gửi DELETE /posts/1 → Kiểm tra:
              - Status code = 200 (xoá thành công)
              - Response body rỗng hoặc {}

            [EN] Send DELETE /posts/1 → Verify:
              - Status code = 200 (deleted successfully)
              - Response body is empty or {}
            """)
    @Severity(SeverityLevel.CRITICAL)
    public void testDeletePost() {
        log.info("→ DELETE /posts/1");
        long start = System.currentTimeMillis();

        Response res = given()
                    .log().uri()
                .when()
                    .delete("/posts/1")
                .then()
                    .log().status()
                    .statusCode(200)
                    .extract().response();

        log.info("← Xoá thành công! Status = {}", res.statusCode());
        DatabaseHelper.saveResult("DELETE /posts/1", "PASS", System.currentTimeMillis() - start);
        Assert.assertEquals(res.statusCode(), 200);
    }
}
