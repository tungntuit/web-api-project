package test.utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;

public class ExcelReader {

    private static final String BASE_PATH = "src/test/resources/testdata/";

    public static List<Map<String, String>> readFile(String relativePath) {
        return readFile(relativePath, 0);
    }

    public static List<Map<String, String>> readFile(String relativePath, int sheetIndex) {
        String fullPath = BASE_PATH + relativePath;
        List<Map<String, String>> result = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(fullPath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(sheetIndex);
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) return result;

            List<String> headers = new ArrayList<>();
            for (Cell cell : headerRow) {
                headers.add(cell.getStringCellValue().trim());
            }

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || isRowEmpty(row)) continue;

                Map<String, String> map = new LinkedHashMap<>();
                for (int j = 0; j < headers.size(); j++) {
                    String header = headers.get(j);
                    if (header.isEmpty()) continue;
                    Cell cell = row.getCell(j, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    map.put(header, getCellValue(cell));
                }
                result.add(map);
            }

        } catch (IOException e) {
            throw new RuntimeException("Cannot read Excel: " + fullPath, e);
        }

        return result;
    }

    public static List<Map<String, String>> readSheet(String relativePath, String sheetName) {
        String fullPath = BASE_PATH + relativePath;
        List<Map<String, String>> result = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(fullPath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) throw new RuntimeException("Sheet not found: " + sheetName);

            Row headerRow = sheet.getRow(0);
            if (headerRow == null) return result;

            List<String> headers = new ArrayList<>();
            for (Cell cell : headerRow) {
                headers.add(cell.getStringCellValue().trim());
            }

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || isRowEmpty(row)) continue;

                Map<String, String> map = new LinkedHashMap<>();
                for (int j = 0; j < headers.size(); j++) {
                    String header = headers.get(j);
                    if (header.isEmpty()) continue;
                    Cell cell = row.getCell(j, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    map.put(header, getCellValue(cell));
                }
                result.add(map);
            }

        } catch (IOException e) {
            throw new RuntimeException("Cannot read Excel: " + fullPath, e);
        }

        return result;
    }

    public static Object[][] toDataProvider(String relativePath) {
        return toList(readFile(relativePath));
    }

    public static Object[][] toDataProvider(String relativePath, int sheetIndex) {
        return toList(readFile(relativePath, sheetIndex));
    }

    public static Object[][] toDataProvider(String relativePath, String sheetName) {
        return toList(readSheet(relativePath, sheetName));
    }

    private static Object[][] toList(List<Map<String, String>> data) {
        Object[][] result = new Object[data.size()][1];
        for (int i = 0; i < data.size(); i++) {
            result[i][0] = data.get(i);
        }
        return result;
    }

    private static String getCellValue(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:  return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell))
                    return cell.getLocalDateTimeCellValue().toString();
                double val = cell.getNumericCellValue();
                return val == Math.floor(val) ? String.valueOf((long) val) : String.valueOf(val);
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            case FORMULA: return cell.getCellFormula();
            default:      return "";
        }
    }

    private static boolean isRowEmpty(Row row) {
        for (Cell cell : row) {
            if (cell.getCellType() != CellType.BLANK
                    && !cell.toString().trim().isEmpty()) return false;
        }
        return true;
    }
}
