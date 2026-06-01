package com.baicaoyuan.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class UserVO {

    private Long id;

    private String username;

    private String realName;

    private String phone;

    private String email;

    private Integer gender;

    private String avatar;

    private String role;

    private String roleName;

    private Long centerId;

    private String centerName;

    private Integer status;

    private LocalDateTime createTime;
}
