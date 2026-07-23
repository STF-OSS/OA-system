package com.oa7.service.Impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.oa7.dao.NoticeDao;
import com.oa7.pojo.Notice;
import com.oa7.pojo.NoticeRead;
import com.oa7.pojo.NoticeTarget;
import com.oa7.service.NoticeService;
import com.oa7.util.RESP;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class NoticeServiceImpl implements NoticeService {

    private static final Logger log = LoggerFactory.getLogger(NoticeServiceImpl.class);

    @Autowired
    private NoticeDao noticeDao;

    @Override
    @Transactional
    public RESP addNotice(Notice notice) {
        if (notice.getTitle() == null || notice.getTitle().trim().isEmpty()) {
            return RESP.error(400, "公告标题不能为空");
        }
        if (notice.getContent() == null || notice.getContent().trim().isEmpty()) {
            return RESP.error(400, "公告内容不能为空");
        }

        notice.setStatus("draft");
        notice.setCreator("管理员");
        noticeDao.insertNotice(notice);

        if (notice.getTargets() != null && !notice.getTargets().isEmpty()) {
            for (NoticeTarget target : notice.getTargets()) {
                target.setNoticeId(notice.getId());
                noticeDao.insertNoticeTarget(target);
            }
        }

        log.info("添加公告: id={}, title={}", notice.getId(), notice.getTitle());
        return RESP.ok(notice);
    }

    @Override
    @Transactional
    public RESP updateNotice(Notice notice) {
        Notice existing = noticeDao.selectById(notice.getId());
        if (existing == null) {
            return RESP.error(404, "公告不存在");
        }

        if (notice.getTitle() == null || notice.getTitle().trim().isEmpty()) {
            return RESP.error(400, "公告标题不能为空");
        }
        if (notice.getContent() == null || notice.getContent().trim().isEmpty()) {
            return RESP.error(400, "公告内容不能为空");
        }

        if ("published".equals(existing.getStatus())) {
            notice.setStatus(existing.getStatus());
        }
        if (notice.getStatus() == null) {
            notice.setStatus(existing.getStatus());
        }

        notice.setUpdateTime(LocalDateTime.now());
        noticeDao.updateNotice(notice);

        noticeDao.deleteNoticeTargets(notice.getId());
        if (notice.getTargets() != null && !notice.getTargets().isEmpty()) {
            for (NoticeTarget target : notice.getTargets()) {
                target.setNoticeId(notice.getId());
                noticeDao.insertNoticeTarget(target);
            }
        }

        log.info("更新公告: id={}, title={}", notice.getId(), notice.getTitle());
        return RESP.ok(notice);
    }

    @Override
    @Transactional
    public RESP deleteNotice(int id) {
        Notice notice = noticeDao.selectById(id);
        if (notice == null) {
            return RESP.error(404, "公告不存在");
        }

        noticeDao.deleteNoticeTargets(id);
        noticeDao.deleteNotice(id);

        log.info("删除公告: id={}, title={}", id, notice.getTitle());
        return RESP.ok("删除成功");
    }

    @Override
    public RESP selectByPage(int currentPage, int pageSize) {
        PageHelper.startPage(currentPage, pageSize);
        List<Notice> list = noticeDao.selectByPage();
        PageInfo<Notice> pageInfo = new PageInfo<>(list);
        return RESP.ok(list, currentPage, (int) pageInfo.getTotal());
    }

    @Override
    public RESP selectById(int id) {
        Notice notice = noticeDao.selectById(id);
        if (notice == null) {
            return RESP.error(404, "公告不存在");
        }
        List<NoticeTarget> targets = noticeDao.selectTargetsByNoticeId(id);
        notice.setTargets(targets);
        return RESP.ok(notice);
    }

    @Override
    @Transactional
    public RESP publishNotice(int id) {
        Notice notice = noticeDao.selectById(id);
        if (notice == null) {
            return RESP.error(404, "公告不存在");
        }

        if (notice.getTargets() == null || notice.getTargets().isEmpty()) {
            List<NoticeTarget> targets = noticeDao.selectTargetsByNoticeId(id);
            if (targets == null || targets.isEmpty()) {
                return RESP.error(400, "请先设置公告目标对象");
            }
            notice.setTargets(targets);
        }

        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Shanghai"));
        notice.setPublishTime(now);
        if (notice.getExpireTime() == null) {
            notice.setExpireTime(now.plus(7, ChronoUnit.DAYS));
        }

        noticeDao.publishNotice(notice);
        log.info("发布公告: id={}, title={}", id, notice.getTitle());
        return RESP.ok(notice);
    }

    @Override
    public RESP getNoticesByEmpNumber(int empNumber) {
        List<Notice> notices = noticeDao.selectNoticesByEmpNumber(empNumber);
        return RESP.ok(notices);
    }

    @Override
    public RESP getUnreadNoticesByEmpNumber(int empNumber) {
        List<Notice> notices = noticeDao.selectUnreadNoticesByEmpNumber(empNumber);
        return RESP.ok(notices);
    }

    @Override
    @Transactional
    public RESP markAsRead(int noticeId, int empNumber) {
        NoticeRead existing = noticeDao.selectNoticeRead(noticeId, empNumber);
        if (existing == null) {
            NoticeRead read = new NoticeRead();
            read.setNoticeId(noticeId);
            read.setEmpNumber(empNumber);
            noticeDao.insertNoticeRead(read);
        }
        return RESP.ok("已标记为已读");
    }
}
