package com.baicaoyuan.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ControllerOpenApiTagTest {

    @Test
    void coreControllersHaveRoleBasedOpenApiTags() {
        Map<Class<?>, String> expectedTags = Map.ofEntries(
                Map.entry(AuthController.class, "认证与账号"),
                Map.entry(FamilyController.class, "家属端"),
                Map.entry(CaregiverController.class, "护工端"),
                Map.entry(ElderlyPortalController.class, "老人端"),
                Map.entry(AnnouncementController.class, "机构公告"),
                Map.entry(CenterManagementController.class, "机构管理者"),
                Map.entry(ActivityController.class, "机构活动管理"),
                Map.entry(ElderlyController.class, "机构老人档案"),
                Map.entry(HealthController.class, "健康数据"),
                Map.entry(SystemOperationsController.class, "系统管理员运维"),
                Map.entry(CenterController.class, "系统机构管理"),
                Map.entry(UserController.class, "系统账号管理"),
                Map.entry(FileController.class, "文件上传")
        );

        expectedTags.forEach((controller, expectedName) -> {
            Tag tag = controller.getAnnotation(Tag.class);
            assertNotNull(tag, controller.getSimpleName() + " should declare @Tag");
            assertEquals(expectedName, tag.name());
        });
    }
}
