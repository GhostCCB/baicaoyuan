package com.baicaoyuan.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class LoginVO {

    private String token;

    private UserVO userInfo;

    private java.util.List<String> roles;

    private Long expireTime;
}
