package com.baicaoyuan.security;

import java.util.Set;

public final class RoleConstants {

    public static final String ADMIN = "admin";
    public static final String CENTER_ADMIN = "center_admin";
    public static final String CAREGIVER = "caregiver";
    public static final String ELDERLY = "elderly";
    public static final String FAMILY = "family";

    public static final Set<String> ALL = Set.of(ADMIN, CENTER_ADMIN, CAREGIVER, ELDERLY, FAMILY);

    private RoleConstants() {
    }
}
