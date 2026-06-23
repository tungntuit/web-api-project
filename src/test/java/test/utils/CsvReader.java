package test.utils;

import com.opencsv.CSVParser;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvException;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class CsvReader {

    private static final String BASE_PATH = "src/test/resources/testdata/";

    public static List<Map<String, String>> readFile(String relativePath) {
        String fullPath = BASE_PATH + relativePath;
        List<Map<String, String>> result = new ArrayList<>();

        CSVParser parser = new CSVParserBuilder()
                .withSeparator(',')
                .withQuoteChar('"')
                .withIgnoreLeadingWhiteSpace(true)
                .build();

        try (Reader reader = new InputStreamReader(new FileInputStream(fullPath), StandardCharsets.UTF_8);
             com.opencsv.CSVReader csvReader = new CSVReaderBuilder(reader).withCSVParser(parser).build()) {

            List<String[]> rows = csvReader.readAll();
            if (rows.size() < 2) return result;

            String[] headers = rows.get(0);

            for (int i = 1; i < rows.size(); i++) {
                String[] row = rows.get(i);
                if (isRowEmpty(row)) continue;

                Map<String, String> map = new LinkedHashMap<>();
                for (int j = 0; j < headers.length; j++) {
                    String header = headers[j].trim();
                    String value  = (j < row.length) ? row[j].trim() : "";
                    if (!header.isEmpty()) map.put(header, value);
                }
                result.add(map);
            }

        } catch (IOException | CsvException e) {
            throw new RuntimeException("Cannot read CSV: " + fullPath, e);
        }

        return result;
    }

    public static Object[][] toDataProvider(String relativePath) {
        List<Map<String, String>> data = readFile(relativePath);
        Object[][] result = new Object[data.size()][1];
        for (int i = 0; i < data.size(); i++) {
            result[i][0] = data.get(i);
        }
        return result;
    }

    private static boolean isRowEmpty(String[] row) {
        for (String cell : row) {
            if (cell != null && !cell.trim().isEmpty()) return false;
        }
        return true;
    }
}
