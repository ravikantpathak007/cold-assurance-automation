package com.coldassurance.config;

/**
 * Approved QA test identities for Cognito gateway sign-in.
 */
public enum TestRole {

    PRODUCTION_HEAD(
            "auth.production_head.username",
            "auth.production_head.password"),

    ORG_SUPERADMIN(
            "auth.org_superadmin.username",
            "auth.org_superadmin.password");

    private final String usernameKey;
    private final String passwordKey;

    TestRole(String usernameKey, String passwordKey) {
        this.usernameKey = usernameKey;
        this.passwordKey = passwordKey;
    }

    public String usernameKey() {
        return usernameKey;
    }

    public String passwordKey() {
        return passwordKey;
    }
}
