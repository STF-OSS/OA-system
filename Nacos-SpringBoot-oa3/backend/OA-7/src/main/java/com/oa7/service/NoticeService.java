package com.oa7.service;

import com.oa7.pojo.Notice;
import com.oa7.util.RESP;

public interface NoticeService {

    RESP addNotice(Notice notice);

    RESP updateNotice(Notice notice);

    RESP deleteNotice(int id);

    RESP selectByPage(int currentPage, int pageSize);

    RESP selectById(int id);

    RESP publishNotice(int id);

    RESP getNoticesByEmpNumber(int empNumber);

    RESP getUnreadNoticesByEmpNumber(int empNumber);

    RESP markAsRead(int noticeId, int empNumber);
}
