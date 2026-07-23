package com.oa7.pojo;

import lombok.Data;

import java.util.Date;

@Data
public class NoticeTarget {
    private int id;
    private int noticeId;
    private String targetType;
    private String targetId;
    private String targetName;
    private Date createTime;
}
