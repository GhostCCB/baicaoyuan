package com.baicaoyuan.controller;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ControllerSecurityAnnotationTest {

    @Test
    void roleWorkspaceControllersDeclareClassLevelAuthorities() {
        Map<Class<?>, String> expectedAuthorities = Map.ofEntries(
                Map.entry(FamilyController.class, "hasAuthority('family')"),
                Map.entry(CaregiverController.class, "hasAuthority('caregiver')"),
                Map.entry(ElderlyPortalController.class, "hasAuthority('elderly')"),
                Map.entry(CenterManagementController.class, "hasAuthority('center_admin')"),
                Map.entry(ActivityController.class, "hasAuthority('center_admin')"),
                Map.entry(ElderlyController.class, "hasAuthority('center_admin')"),
                Map.entry(SystemOperationsController.class, "hasAuthority('admin')"),
                Map.entry(CenterController.class, "hasAuthority('admin')"),
                Map.entry(UserController.class, "hasAuthority('admin')"),
                Map.entry(TestController.class, "hasAuthority('admin')")
        );

        for (Map.Entry<Class<?>, String> entry : expectedAuthorities.entrySet()) {
            PreAuthorize preAuthorize = entry.getKey().getAnnotation(PreAuthorize.class);
            assertNotNull(preAuthorize, entry.getKey().getSimpleName() + " should declare a class-level authority");
            assertEquals(entry.getValue(), preAuthorize.value(), entry.getKey().getSimpleName() + " authority mismatch");
        }
    }
}
