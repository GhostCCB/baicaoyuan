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
    void publicRegistrationCannotGrantAdministratorRole() {
        RegisterDTO dto = new RegisterDTO();
        dto.setUsername("new-family");
        dto.setPassword("password");
        dto.setRole(RoleConstants.ADMIN);
        when(passwordEncoder.encode("password")).thenReturn("encoded");

        authService.register(dto);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).insert(captor.capture());
        assertEquals(RoleConstants.FAMILY, captor.getValue().getRole());
    }
}
