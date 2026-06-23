package test.tests.api;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import test.base.BaseApiTest;

import java.util.Map;

import static test.utils.CsvReader.toDataProvider;

public class DomesticTransferTest extends BaseApiTest {

    @DataProvider(name = "data", parallel = false)
    public Object[][] data() {
        return toDataProvider("api/Data_DomesticTransfer.csv");
    }

    @Test(dataProvider = "data")
    public void test(Map<String, String> data) {
        runTest(data);
    }
}
