package test.api;

import io.restassured.response.Response;
import org.testng.SkipException;
import test.config.ConfigReader;
import test.constants.ApiConstants;
import test.utils.DateTimeUtils;
import test.utils.RandomUtils;

import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.StringReader;
import java.net.URL;
import java.util.Base64;
import java.util.Map;
import java.util.regex.Pattern;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

public class ApiHelper extends BaseApi {

    // ── Auth ──────────────────────────────────────────────────────────────────

    public static String basicAuth(String username, String password) {
        String credentials = username + ":" + password;
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes());
    }

    public static String basicAuth() {
        return basicAuth(ConfigReader.get("username"), ConfigReader.get("password"));
    }

    // ── Logging ───────────────────────────────────────────────────────────────

    public static void logRequest(String testCase, String endpoint, String body, Response response) {
        System.out.printf("Testcase: %s%nURL: %s%nRequest:%n%s%nResponse:%n%s%n",
                testCase, endpoint, body, response.getBody().asString());
    }

    // ── Response ──────────────────────────────────────────────────────────────

    public static String getField(Response response, String path) {
        return response.jsonPath().getString(path);
    }

    public static void verifyStatusCode(Response response, int expected) {
        int actual = response.getStatusCode();
        if (actual != expected) {
            throw new AssertionError(
                    "HTTP status mismatch. Expected: " + expected + ", Actual: " + actual
                    + "\nBody: " + response.getBody().asString());
        }
    }

    public static void verifyField(Response response, String path, String expected) {
        String actual = getField(response, path);
        if (!expected.equals(actual)) {
            throw new AssertionError(
                    "Field [" + path + "] mismatch. Expected: " + expected + ", Actual: " + actual
                    + "\nBody: " + response.getBody().asString());
        }
    }

    /**
     * Maps the Flat column value to an HTTP status code.
     * Port of Katalon's verifyStatusCodeAndRespCode switch block.
     */
    public static int mapFlatToStatus(String flat) {
        if (flat == null) return 200;
        switch (flat.trim()) {
            case ApiConstants.NO_AUTHORIZE:              return 403;
            case ApiConstants.UNAUTHORIZE:               return 401;
            case ApiConstants.BAD_REQUEST:               return 400;
            case ApiConstants.NOT_FOUND_URL:             return 404;
            case ApiConstants.CONFLICT:
            case ApiConstants.DUPLICATE_TRANSMISSION:
            case ApiConstants.DUPLICATE_TRANSACTION:     return 409;
            default:                                     return 200;
        }
    }

    /**
     * Combined verify: HTTP status + responseCode field + optional schema.
     * Port of Katalon's verifyStatusCodeAndRespCode.
     * NOT_RUN / SKIP throw SkipException instead of failing.
     */
    public static void verifyStatusCodeAndRespCode(String flat, Response response, String expectedRespCode) {
        verifyStatusCodeAndRespCode(flat, response, expectedRespCode, "");
    }

    public static void verifyStatusCodeAndRespCode(String flat, Response response, String expectedRespCode, String schemaFile) {
        if (flat == null) flat = "";
        switch (flat.trim()) {
            case ApiConstants.NOT_RUN:
                System.out.println("Test case not run");
                throw new SkipException("Not run");
            case ApiConstants.SKIP:
                throw new SkipException("Skipped");
        }
        verifyStatusCode(response, mapFlatToStatus(flat));
        if (!expectedRespCode.isEmpty()) {
            String actual = extractResponseCode(response);
            if (!expectedRespCode.equals(actual)) {
                throw new AssertionError(
                        "responseCode mismatch. Expected: " + expectedRespCode + ", Actual: " + actual
                        + "\nBody: " + response.getBody().asString());
            }
        }
        if (!schemaFile.isEmpty() && ApiConstants.SUCCESS.equals(flat.trim())) {
            String body = response.getBody().asString();
            if (body.trim().startsWith("<")) {
                validateXmlSchema(response, schemaFile);
            } else {
                validateJsonSchema(response, schemaFile);
            }
            System.out.println("Schema validation passed: " + schemaFile);
        }
    }

    // ── Schema validation ─────────────────────────────────────────────────────

    public static void validateJsonSchema(Response response, String schemaFile) {
        response.then().assertThat()
                .body(matchesJsonSchemaInClasspath("schemas/" + schemaFile + ".json"));
    }

    public static void validateXmlSchema(Response response, String schemaFile) {
        try {
            URL xsd = ApiHelper.class.getClassLoader().getResource("schemas/" + schemaFile + ".xsd");
            if (xsd == null) throw new RuntimeException("Schema file not found: schemas/" + schemaFile + ".xsd");
            SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            Validator validator = factory.newSchema(xsd).newValidator();
            validator.validate(new StreamSource(new StringReader(response.getBody().asString())));
        } catch (AssertionError e) {
            throw e;
        } catch (Exception e) {
            throw new AssertionError("XML schema validation failed [" + schemaFile + "]: " + e.getMessage());
        }
    }

    /**
     * Extract responseCode from JSON response, trying multiple field paths.
     * Port of Katalon's JsonSlurper multi-path extraction:
     *   result.responseCode → respCode → RespCode → responseCode → ResponseCode → result.Success → Success
     */
    public static String extractResponseCode(Response response) {
        String[] paths = {
            "result.responseCode", "respCode", "RespCode",
            "responseCode", "ResponseCode", "result.Success", "Success"
        };
        for (String path : paths) {
            try {
                String val = response.jsonPath().getString(path);
                if (val != null) return val;
            } catch (Exception ignored) {}
        }
        return null;
    }

    // ── Request body — auto-fill dynamic placeholders ─────────────────────────

    public static String fillBody(String body) {
        if (body.contains("${requestDateTime}"))
            body = body.replace("${requestDateTime}", DateTimeUtils.nowDefault());
        if (body.contains("${requestID}"))
            body = body.replace("${requestID}", RandomUtils.uuid());
        if (body.contains("${stanId}"))
            body = body.replace("${stanId}", RandomUtils.refNumber("IB", 9));
        if (body.contains("${timestamp}"))
            body = body.replace("${timestamp}", DateTimeUtils.timestamp());
        if (body.contains("${mobilePhone}"))
            body = body.replace("${mobilePhone}", RandomUtils.phoneNumber());
        if (body.contains("${isoTimestamp}"))
            body = body.replace("${isoTimestamp}", DateTimeUtils.isoTimestamp());
        return body;
    }

    // ── Request body — fill from CSV row / data map ───────────────────────────

    /**
     * Replace ${key} placeholders with values from the data map.
     * Special values:
     *   N/A    → empty string ""
     *   NULL   → JSON null  (strips surrounding quotes in template)
     *   REMOVE → removes entire JSON key-value pair from template
     * After data substitution, auto-fills remaining dynamic placeholders.
     */
    public static String fillBody(String body, Map<String, String> data) {
        for (Map.Entry<String, String> entry : data.entrySet()) {
            String key   = entry.getKey();
            String value = entry.getValue();
            String placeholder = "${" + key + "}";

            if (!body.contains(placeholder)) continue;

            if ("REMOVE".equals(value)) {
                body = removeJsonField(body, key, placeholder);
            } else if ("NULL".equals(value)) {
                // Replace "\"${key}\"" → null (strip surrounding quotes in JSON string)
                body = body.replace("\"" + placeholder + "\"", "null");
            } else if (value == null || value.isEmpty() || "N/A".equals(value)) {
                body = body.replace(placeholder, "");
            } else {
                body = body.replace(placeholder, value);
            }
        }
        // auto-fill remaining dynamic placeholders
        return fillBody(body);
    }

    /**
     * Load the default template from ObjectRepo column, fill with data row values.
     * If the data row has a non-empty "RequestBody" column, use that as the template instead.
     */
    public static String buildBody(Map<String, String> data) {
        String customBody = data.getOrDefault("RequestBody", "").trim();
        String template = customBody.isEmpty()
                ? BodyTemplate.load(data.get("ObjectRepo"))
                : customBody;
        return fillBody(template, data);
    }

    // ── Internal ──────────────────────────────────────────────────────────────

    private static String removeJsonField(String body, String key, String placeholder) {
        String escapedKey  = Pattern.quote(key);
        String escapedPh   = Pattern.quote(placeholder);

        // "key" : "${placeholder}" ,   (middle field — trailing comma)
        body = body.replaceAll(
                "\"" + escapedKey + "\"\\s*:\\s*\"" + escapedPh + "\"\\s*,\\s*", "");

        // , "key" : "${placeholder}"   (last field — leading comma)
        body = body.replaceAll(
                ",\\s*\"" + escapedKey + "\"\\s*:\\s*\"" + escapedPh + "\"", "");

        // "key":"${placeholder}"       (only field, no comma)
        body = body.replace("\"" + key + "\":\"" + placeholder + "\"", "");

        return body;
    }
}
