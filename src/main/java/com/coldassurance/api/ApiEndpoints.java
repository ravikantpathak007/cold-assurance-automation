package com.coldassurance.api;

import com.coldassurance.constants.FrameworkEnums.ApiEndpoint;
import com.coldassurance.constants.FrameworkEnums.HttpHeader;

/**
 * @deprecated Use {@link com.coldassurance.constants.FrameworkEnums.ApiEndpoint}
 * and {@link com.coldassurance.constants.FrameworkEnums.HttpHeader} instead.
 */
@Deprecated(since = "1.0.0", forRemoval = false)
public final class ApiEndpoints {

    public static final String AUTH_SESSION = ApiEndpoint.AUTH_SESSION.path();
    public static final String AUTH_LOGOUT = ApiEndpoint.AUTH_LOGOUT.path();
    public static final String ME_PROFILE = ApiEndpoint.ME_PROFILE.path();
    public static final String PLANTS = ApiEndpoint.PLANTS.path();
    public static final String TENANTS = ApiEndpoint.TENANTS.path();
    public static final String TENANT_USERS = ApiEndpoint.TENANT_USERS.path();
    public static final String ASSURANCE = ApiEndpoint.ASSURANCE.path();
    public static final String NOTIFICATION_READS = ApiEndpoint.NOTIFICATION_READS.path();
    public static final String HEADER_REQUEST_ID = HttpHeader.REQUEST_ID.value();

    private ApiEndpoints() {
    }
}
