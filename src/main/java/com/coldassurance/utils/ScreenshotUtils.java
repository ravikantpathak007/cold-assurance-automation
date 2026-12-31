package com.coldassurance.utils;

import com.coldassurance.constants.FrameworkEnums.ArtifactDir;
import com.coldassurance.driver.DriverManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Captures PNG screenshots for failure evidence and Allure attachments.
 */
public final class ScreenshotUtils {

    private static final Logger LOG = LoggerUtil.getLogger(ScreenshotUtils.class);
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtils() {
    }

    public static byte[] captureBytes() {
        if (!DriverManager.hasDriver()) {
            LOG.warn("Screenshot skipped — no active WebDriver");
            return new byte[0];
        }
        WebDriver driver = DriverManager.getDriver();
        if (!(driver instanceof TakesScreenshot takesScreenshot)) {
            LOG.warn("Driver does not support screenshots: {}", driver.getClass().getName());
            return new byte[0];
        }
        return takesScreenshot.getScreenshotAs(OutputType.BYTES);
    }

    public static Path captureToFile(String testName) {
        byte[] bytes = captureBytes();
        if (bytes.length == 0) {
            return null;
        }
        try {
            Path dir = Paths.get(ArtifactDir.SCREENSHOTS.path());
            Files.createDirectories(dir);
            String safeName = testName.replaceAll("[^a-zA-Z0-9-_]", "_");
            Path file = dir.resolve(safeName + "_" + TS.format(LocalDateTime.now()) + ".png");
            Files.write(file, bytes);
            LOG.info("Screenshot saved: {}", file.toAbsolutePath());
            return file;
        } catch (IOException ex) {
            LOG.error("Failed to write screenshot: {}", ex.getMessage());
            return null;
        }
    }
}
