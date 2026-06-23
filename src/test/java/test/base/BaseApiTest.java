package test.base;

import io.restassured.response.Response;
import org.testng.annotations.Listeners;
import test.api.ApiHelper;
import test.api.BaseApi;
import test.listeners.AllureListener;

import java.util.Map;

@Listeners(AllureListener.class)
public abstract class BaseApiTest {

    protected String schemaFile() { return ""; }

    protected void runTest(Map<String, String> data) {
        String auth     = data.getOrDefault("AUTH", "").trim();
        String endpoint = data.get("ENDPOINT");
        String body     = ApiHelper.buildBody(data);

        Response response = auth.isEmpty()
                ? BaseApi.post(endpoint, body)
                : BaseApi.withAuth(auth).body(body).post(endpoint);

        ApiHelper.logRequest(data.get("TestCase"), endpoint, body, response);

        ApiHelper.verifyStatusCodeAndRespCode(
                data.get("Flat"),
                response,
                data.getOrDefault("responseCode", "").trim(),
                schemaFile()
        );
    }
}
