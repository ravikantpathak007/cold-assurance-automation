package com.coldassurance.tests.base;

import com.coldassurance.database.DatabaseUtils;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Database Foundation")
@Feature("Read-only enforcement")
public class DatabaseReadOnlyGuardTest {

    @Test(groups = {"regression", "database", "smoke", "foundation"},
            description = "Verify mutating SQL is rejected by the read-only database guard")
    @Description("Mutating SQL is rejected by DatabaseUtils before any connection is opened.")
    public void rejectsMutatingSql() {
        Assert.assertThrows(UnsupportedOperationException.class,
                () -> DatabaseUtils.assertReadOnlySql("DELETE FROM assets"));
        Assert.assertThrows(UnsupportedOperationException.class,
                () -> DatabaseUtils.assertReadOnlySql("UPDATE tenants SET status='x'"));
        Assert.assertThrows(UnsupportedOperationException.class,
                () -> DatabaseUtils.assertReadOnlySql("TRUNCATE TABLE alarms"));
    }

    @Test(groups = {"regression", "database", "smoke", "foundation"},
            description = "Verify SELECT and WITH statements are accepted by the read-only database guard")
    @Description("SELECT and WITH statements are accepted by the read-only guard.")
    public void acceptsSelectSql() {
        DatabaseUtils.assertReadOnlySql("SELECT 1");
        DatabaseUtils.assertReadOnlySql("WITH x AS (SELECT 1 AS n) SELECT n FROM x");
    }
}
