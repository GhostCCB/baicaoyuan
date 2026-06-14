package com.baicaoyuan.vo;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ElderlyVO {

    private Long id;

    private String name;

    private Integer gender;

    private String genderName;

    private LocalDate birthDate;

    private Integer age;

    private String idCard;

    private String phone;

    private String address;

    private String roomNumber;

    private String bedNumber;

    private String careLevel;

    private String emergencyContact;

    private String emergencyPhone;

    private String medicalHistory;

    private String allergies;

    private String healthStatus;

    private Long centerId;

    private String centerName;

    private Long caregiverId;

    private String caregiverName;

    private String photo;

    private Integer status;

    private LocalDateTime createTime;
}
