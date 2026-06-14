package com.baicaoyuan.service;

import com.baicaoyuan.dto.LoginDTO;
import com.baicaoyuan.dto.PasswordDTO;
import com.baicaoyuan.dto.RegisterDTO;
import com.baicaoyuan.vo.CaptchaVO;
import com.baicaoyuan.vo.LoginVO;
import com.baicaoyuan.vo.UserVO;

public interface AuthService {

    LoginVO login(LoginDTO dto);

    void logout();

    UserVO getCurrentUser();

    void changePassword(PasswordDTO dto);

    void register(RegisterDTO dto);

    CaptchaVO generateCaptcha();

    boolean validateCaptcha(String captchaId, String captchaCode);
}
