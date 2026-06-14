package com.baicaoyuan.security;

import com.baicaoyuan.entity.ActivityCenter;
import com.baicaoyuan.entity.User;
import com.baicaoyuan.mapper.ActivityCenterMapper;
import com.baicaoyuan.mapper.UserMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CurrentUserServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private ActivityCenterMapper centerMapper;

    private CurrentUserService currentUserService;
    private User centerAdmin;

    @BeforeEach
    void setUp() {
        currentUserService = new CurrentUserService(userMapper, centerMapper);

        centerAdmin = new User();
        centerAdmin.setId(3L);
        centerAdmin.setUsername("center");
        centerAdmin.setRole(RoleConstants.CENTER_ADMIN);
        centerAdmin.setCenterId(9L);
        centerAdmin.setStatus(1);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("center", null, List.of())
        );
        when(userMapper.selectOne(any())).thenReturn(centerAdmin);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void returnsCenterIdWhenCurrentInstitutionIsActive() {
        ActivityCenter center = new ActivityCenter();
        center.setId(9L);
        center.setStatus("active");
        when(centerMapper.selectById(9L)).thenReturn(center);

        assertEquals(9L, currentUserService.requireCenterId());
    }

    @Test
    void rejectsInstitutionUserWithoutCenterId() {
        centerAdmin.setCenterId(null);

        assertThrows(AccessDeniedException.class, currentUserService::requireCenterId);
    }

    @Test
    void rejectsInstitutionUserWhenCenterIsDisabled() {
        ActivityCenter center = new ActivityCenter();
        center.setId(9L);
        center.setStatus("disabled");
        when(centerMapper.selectById(9L)).thenReturn(center);

        assertThrows(AccessDeniedException.class, currentUserService::requireCenterId);
    }

    @Test
    void rejectsWrongRole() {
        assertThrows(
                AccessDeniedException.class,
                () -> currentUserService.requireRole(RoleConstants.ADMIN)
        );
    }
}
