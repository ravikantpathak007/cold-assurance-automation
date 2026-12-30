package com.coldassurance.reporting;

import com.coldassurance.utils.LoggerUtil;
import org.apache.logging.log4j.Logger;
import org.testng.ISuite;
import org.testng.ISuiteResult;
import org.testng.ITestContext;
import org.testng.ITestResult;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Publishes a single project-root {@code testng-failed.xml} after every suite.
 * <ul>
 *   <li>On failures: write/replace {@code testng-failed.xml} with only the failed {@code @Test} methods.</li>
 *   <li>On zero failures: delete {@code testng-failed.xml} so {@code -Pfailed} cannot pick a stale suite.</li>
 * </ul>
 * Generated locally from the live suite result (does not race Surefire's copy under {@code target/}).
 */
public final class FailedSuitePublisher {

    public static final Path FAILED_SUITE_FILE = Paths.get("testng-failed.xml");
    private static final Logger LOG = LoggerUtil.getLogger(FailedSuitePublisher.class);

    private FailedSuitePublisher() {
    }

    public static void publish(ISuite suite) {
        Map<String, Set<String>> failedMethodsByClass = collectFailedMethods(suite);
        if (failedMethodsByClass.isEmpty()) {
            deletePublishedFailedSuite();
            return;
        }
        try {
            String xml = renderFailedSuiteXml(suite.getName(), failedMethodsByClass);
            Files.writeString(FAILED_SUITE_FILE, xml, StandardCharsets.UTF_8);
            int methodCount = failedMethodsByClass.values().stream().mapToInt(Set::size).sum();
            LOG.info("Published failed suite ({} class(es), {} method(s)) → {}",
                    failedMethodsByClass.size(), methodCount, FAILED_SUITE_FILE.toAbsolutePath());
        } catch (IOException ex) {
            LOG.error("Could not publish {}: {}", FAILED_SUITE_FILE, ex.toString(), ex);
        }
    }

    public static void deletePublishedFailedSuite() {
        try {
            if (Files.deleteIfExists(FAILED_SUITE_FILE)) {
                LOG.info("No remaining failures — removed {}", FAILED_SUITE_FILE.toAbsolutePath());
            }
        } catch (IOException ex) {
            LOG.warn("Could not delete {}: {}", FAILED_SUITE_FILE, ex.toString());
        }
    }

    private static Map<String, Set<String>> collectFailedMethods(ISuite suite) {
        Map<String, Set<String>> byClass = new LinkedHashMap<>();
        for (ISuiteResult result : suite.getResults().values()) {
            ITestContext ctx = result.getTestContext();
            Collection<ITestResult> failed = ctx.getFailedTests().getAllResults();
            for (ITestResult testResult : failed) {
                String className = testResult.getTestClass().getName();
                String methodName = testResult.getMethod().getMethodName();
                byClass.computeIfAbsent(className, key -> new LinkedHashSet<>()).add(methodName);
            }
        }
        return byClass;
    }

    private static String renderFailedSuiteXml(String originalSuiteName, Map<String, Set<String>> failedMethodsByClass) {
        String suiteName = "Failed suite [" + (originalSuiteName == null ? "Cold Assurance" : originalSuiteName) + "]";
        StringBuilder classes = new StringBuilder();
        for (Map.Entry<String, Set<String>> entry : failedMethodsByClass.entrySet()) {
            classes.append("      <class name=\"").append(entry.getKey()).append("\">\n");
            classes.append("        <methods>\n");
            List<String> methods = new ArrayList<>(entry.getValue());
            methods.sort(String::compareTo);
            for (String method : methods) {
                classes.append("          <include name=\"").append(method).append("\"/>\n");
            }
            classes.append("        </methods>\n");
            classes.append("      </class>\n");
        }

        return """
                <?xml version="1.0" encoding="UTF-8"?>
                <!DOCTYPE suite SYSTEM "https://testng.org/testng-1.0.dtd">
                <!--
                  Auto-generated / replaced after each suite with failures.
                  Re-run with: mvn test -Pfailed
                  Do not edit by hand; the next failing suite run overwrites this file.
                -->
                <suite name="%s" verbose="1" parallel="false">
                  <listeners>
                    <listener class-name="com.coldassurance.listeners.TestListener"/>
                    <listener class-name="com.coldassurance.listeners.SuiteReportListener"/>
                    <listener class-name="io.qameta.allure.testng.AllureTestNg"/>
                  </listeners>
                  <test name="Failed">
                    <classes>
                %s    </classes>
                  </test>
                </suite>
                """.formatted(suiteName, classes);
    }
}
