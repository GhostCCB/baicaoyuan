package com.baicaoyuan.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ControllerOpenApiOperationTest {

    private static final List<Class<?>> CORE_CONTROLLERS = List.of(
            AuthController.class,
            FamilyController.class,
            CaregiverController.class,
            ElderlyPortalController.class,
            AnnouncementController.class,
            CenterManagementController.class,
            ActivityController.class,
            ElderlyController.class,
            HealthController.class,
            SystemOperationsController.class,
            CenterController.class,
            UserController.class,
            FileController.class
    );

    private static final Set<Class<? extends Annotation>> MAPPING_ANNOTATIONS = Set.of(
            GetMapping.class,
            PostMapping.class,
            PutMapping.class,
            PatchMapping.class,
            DeleteMapping.class,
            RequestMapping.class
    );

    @Test
    void coreControllerHandlersHaveOperationSummaries() {
        for (Class<?> controller : CORE_CONTROLLERS) {
            for (Method method : controller.getDeclaredMethods()) {
                if (!isRequestHandler(method)) {
                    continue;
                }
                Operation operation = method.getAnnotation(Operation.class);
                assertNotNull(operation, operationMessage(controller, method.getName()));
                assertFalse(operation.summary().isBlank(), operationMessage(controller, method.getName()));
            }
        }
    }

    private static boolean isRequestHandler(Method method) {
        return MAPPING_ANNOTATIONS.stream().anyMatch(method::isAnnotationPresent);
    }

    private static String operationMessage(Class<?> controller, String methodName) {
        return controller.getSimpleName() + "." + methodName + " should declare @Operation with summary";
    }
}
