package com.oa7.pojo;

import lombok.Data;

import java.util.Date;

@Data
public class NoticeRead {
    private int id;
    private int noticeId;
    private int empNumber;
    private Date readTime;
}
