package com.campustrade.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PublicUserProfileVO {

    private Long id;
    private String nickname;
    private String avatar;
    private String school;
    private Integer verified;
    private Integer creditScore;
    private LocalDateTime createTime;
}
