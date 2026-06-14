package com.baicaoyuan.service;

import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.entity.User;
import com.baicaoyuan.mapper.ActivityCenterMapper;
import com.baicaoyuan.mapper.UserMapper;
import com.baicaoyuan.security.CurrentUserService;
import com.baicaoyuan.service.impl.UserServiceImpl;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BlankStatusFilterTest {

    @Mock private UserMapper userMapper;
    @Mock private ActivityCenterMapper centerMapper;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private CurrentUserService currentUserService;

    @InjectMocks
    private UserServiceImpl service;

    @Test
    void blankStatusDoesNotAddAStatusCondition() {
        Page<User> result = new Page<>(1, 10, 0);
        result.setRecords(List.of());
        when(userMapper.selectPage(any(Page.class), any(Wrapper.class))).thenReturn(result);

        PageDTO dto = new PageDTO();
        dto.setStatus(" ");
        service.getPageList(dto);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<LambdaQueryWrapper<User>> wrapperCaptor =
                ArgumentCaptor.forClass(LambdaQueryWrapper.class);
        verify(userMapper).selectPage(any(Page.class), wrapperCaptor.capture());

        assertTrue(wrapperCaptor.getValue().getExpression().getNormal().isEmpty());
    }
}
