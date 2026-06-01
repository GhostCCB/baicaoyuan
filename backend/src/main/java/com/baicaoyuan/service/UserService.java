package com.baicaoyuan.service;

import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.vo.UserVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

public interface UserService {

    Page<UserVO> getPageList(PageDTO dto);

    UserVO getById(Long id);

    void create(UserVO dto);

    void update(Long id, UserVO dto);

    void delete(Long id);

    void resetPassword(Long id);

    void toggleStatus(Long id, Integer status);
}
