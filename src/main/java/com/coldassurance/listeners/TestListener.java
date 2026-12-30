package com.coldassurance.listeners;

import com.coldassurance.config.EnvironmentConfig;
import com.coldassurance.driver.DriverManager;
import com.coldassurance.utils.LoggerUtil;
import com.coldassurance.utils.ScreenshotUtils;
import io.qameta.allure.Allure;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;
import java.nio.file.Path;

/**
 * TestNG listener for execution status logging and failure screenshots.
 */
public class TestListener implements ITestListener {

    private static final Logger LOG = LoggerUtil.getLogger(TestListener.class);

    @Override
    public void onStart(ITestContext context) {
        EnvironmentConfig env = EnvironmentConfig.get();
        LOG.info("========== Suite start: {} | env={} | browser={} ==========",
                context.getSuite().getName(), env.environment(), env.browser());
    }

    @Override
    public void onFinish(ITestContext context) {
        LOG.info("========== Suite finish: {} | passed={} failed={} skipped={} ==========",
                context.getSuite().getName(),
                context.getPassedTests().size(),
                context.getFailedTests().size(),
                context.getSkippedTests().size());
    }

    @Override
    public void onTestStart(ITestResult result) {
        LOG.info("START  :: {}.{}",
                result.getTestClass().getName(),
                result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        LOG.info("PASS   :: {} ({} ms)",
                result.getMethod().getMethodName(),
                durationMs(result));
    }

    @Override
    public void onTestFailure(ITestResult result) {
        LOG.error("FAIL   :: {} ({} ms) — {}",
                result.getMethod().getMethodName(),
                durationMs(result),
                result.getThrowable() != null ? result.getThrowable().getMessage() : "unknown");

        if (EnvironmentConfig.get().captureScreenshotOnFailure() && DriverManager.hasDriver()) {
            Path file = ScreenshotUtils.captureToFile(result.getMethod().getMethodName());
            if (file != null) {
                try {
                    byte[] bytes = java.nio.file.Files.readAllBytes(file);
                    Allure.addAttachment(
                            "Failure screenshot",
                            "image/png",
                            new ByteArrayInputStream(bytes),
                            ".png");
                    LOG.info("Failure screenshot path: {}", file.toAbsolutePath());
                } catch (Exception ex) {
                    LOG.warn("Could not attach screenshot to Allure: {}", ex.getMessage());
                }
            }
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        LOG.warn("SKIP   :: {} — {}",
                result.getMethod().getMethodName(),
                result.getThrowable() != null ? result.getThrowable().getMessage() : "skipped");
    }

    private static long durationMs(ITestResult result) {
        return result.getEndMillis() - result.getStartMillis();
    }
}
