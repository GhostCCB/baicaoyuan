package com.baicaoyuan.service;

import com.baicaoyuan.dto.RegisterDTO;
import com.baicaoyuan.entity.User;
import com.baicaoyuan.mapper.UserMapper;
import com.baicaoyuan.security.CustomUserDetailsService;
import com.baicaoyuan.security.RoleConstants;
import com.baicaoyuan.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceRegistrationTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private CustomUserDetailsService userDetailsService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void publicRegistrationNormalizesFamilyAccountAndCannotGrantAdministratorRole() {
        RegisterDTO dto = new RegisterDTO();
        dto.setUsername(" new-family ");
        dto.setPassword(" password123 ");
        dto.setRealName(" 王小明 ");
        dto.setPhone(" 13900000001 ");
        dto.setEmail(" family@example.com ");
        dto.setRole(RoleConstants.ADMIN);
        when(passwordEncoder.encode("password123")).thenReturn("encoded");

        authService.register(dto);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).insert(captor.capture());
        User saved = captor.getValue();
        assertEquals("new-family", saved.getUsername());
        assertEquals("王小明", saved.getRealName());
        assertEquals("13900000001", saved.getPhone());
        assertEquals("family@example.com", saved.getEmail());
        assertEquals(RoleConstants.FAMILY, saved.getRole());
        assertEquals(1, saved.getStatus());
    }
}
