package com.baicaoyuan.service;

import com.baicaoyuan.entity.User;
import com.baicaoyuan.exception.CustomerException;
import com.baicaoyuan.mapper.ActivityCenterMapper;
import com.baicaoyuan.mapper.UserMapper;
import com.baicaoyuan.security.CurrentUserService;
import com.baicaoyuan.security.RoleConstants;
import com.baicaoyuan.service.impl.UserServiceImpl;
import com.baicaoyuan.vo.UserVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SystemAccountSafetyTest {

    @Mock private UserMapper userMapper;
    @Mock private ActivityCenterMapper centerMapper;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private CurrentUserService currentUserService;

    @InjectMocks
    private UserServiceImpl service;

    @Test
    void administratorCannotDisableOwnAccount() {
        User current = new User();
        current.setId(1L);
        when(currentUserService.requireCurrentUser()).thenReturn(current);
        when(userMapper.selectById(1L)).thenReturn(current);

        assertThrows(CustomerException.class, () -> service.toggleStatus(1L, 0));
        verify(userMapper, never()).updateById(current);
    }

    @Test
    void administratorCannotDemoteOwnAccount() {
        User current = new User();
        current.setId(1L);
        current.setRole(RoleConstants.ADMIN);
        when(currentUserService.requireCurrentUser()).thenReturn(current);
        when(userMapper.selectById(1L)).thenReturn(current);

        UserVO update = new UserVO();
        update.setRole(RoleConstants.FAMILY);

        assertThrows(CustomerException.class, () -> service.update(1L, update));
        verify(userMapper, never()).updateById(current);
    }

    @Test
    void normalAccountEditCannotChangeStatus() {
        User current = new User();
        current.setId(1L);
        current.setRole(RoleConstants.ADMIN);
        current.setStatus(1);
        when(currentUserService.requireCurrentUser()).thenReturn(current);
        when(userMapper.selectById(1L)).thenReturn(current);

        UserVO update = new UserVO();
        update.setRole(RoleConstants.ADMIN);
        update.setStatus(0);
        service.update(1L, update);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).updateById(captor.capture());
        assertEquals(1, captor.getValue().getStatus());
    }

    @Test
    void accountStatusOnlyAcceptsEnabledOrDisabled() {
        assertThrows(CustomerException.class, () -> service.toggleStatus(2L, 7));
        verify(userMapper, never()).updateById(any(User.class));
    }
}
