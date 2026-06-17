package com.baicaoyuan.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ActivityVO {

    private Long id;

    private String title;

    private String description;

    private Long centerId;

    private String centerName;

    private String location;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer maxParticipants;

    private Integer currentParticipants;

    private String status;

    private String coverImage;

    private String summary;

    private String feedbackImages;

    private LocalDateTime createTime;
}
