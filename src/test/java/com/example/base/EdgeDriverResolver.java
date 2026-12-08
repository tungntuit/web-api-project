package com.example.base;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Microsoft retired the public listing on msedgedriver.azureedge.net (the URL Selenium Manager
 * and WebDriverManager still rely on), so automatic EdgeDriver resolution via those libraries is
 * currently broken. This resolves and caches msedgedriver directly from the replacement host,
 * msedgedriver.microsoft.com, which still serves single-file version lookups and direct zip
 * downloads (just not full container listing).
 */
final class EdgeDriverResolver {

    private static final String BASE_URL = "https://msedgedriver.microsoft.com/";
    private static final Path CACHE_DIR = Path.of(System.getProperty("user.home"), ".cache", "edgedriver");

    private EdgeDriverResolver() {
    }

    static synchronized String resolve() {
        try {
            String platform = platformSuffix();
            String version = fetchLatestStableVersion();
            Path driverDir = CACHE_DIR.resolve(version);
            String exeName = platform.startsWith("win") ? "msedgedriver.exe" : "msedgedriver";
            Path driverPath = driverDir.resolve(exeName);

            if (!Files.exists(driverPath)) {
                downloadAndExtract(version, platform, driverDir);
            }
            if (!platform.startsWith("win")) {
                driverPath.toFile().setExecutable(true);
            }
            return driverPath.toAbsolutePath().toString();
        } catch (Exception e) {
            throw new RuntimeException("Khong the tu dong tai EdgeDriver tu " + BASE_URL + ": " + e.getMessage(), e);
        }
    }

    private static String platformSuffix() {
        String os = System.getProperty("os.name").toLowerCase();
        String arch = System.getProperty("os.arch").toLowerCase();
        if (os.contains("win")) {
            return "win64";
        }
        if (os.contains("mac")) {
            return (arch.contains("aarch64") || arch.contains("arm")) ? "mac64_m1" : "mac64";
        }
        return "linux64";
    }

    private static String fetchLatestStableVersion() throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + "LATEST_STABLE")).GET().build();
        HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
        if (response.statusCode() != 200) {
            throw new IOException("Khong lay duoc LATEST_STABLE, HTTP " + response.statusCode());
        }
        return new String(response.body(), StandardCharsets.UTF_16).replace("﻿", "").trim();
    }

    private static void downloadAndExtract(String version, String platform, Path destDir) throws IOException, InterruptedException {
        String zipUrl = BASE_URL + version + "/edgedriver_" + platform + ".zip";
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder(URI.create(zipUrl)).GET().build();
        HttpResponse<InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());
        if (response.statusCode() != 200) {
            throw new IOException("Tai EdgeDriver that bai: HTTP " + response.statusCode() + " tu " + zipUrl);
        }

        Files.createDirectories(destDir);
        try (ZipInputStream zis = new ZipInputStream(response.body())) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (entry.isDirectory()) {
                    continue;
                }
                Path fileName = Path.of(entry.getName()).getFileName();
                Path out = destDir.resolve(fileName);
                Files.copy(zis, out, StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }
}
