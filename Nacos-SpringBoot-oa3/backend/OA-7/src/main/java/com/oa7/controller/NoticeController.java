package com.oa7.controller;

import com.oa7.pojo.Notice;
import com.oa7.service.NoticeService;
import com.oa7.util.RESP;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notices")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    @GetMapping
    public RESP list(
            @RequestParam(defaultValue = "1") int currentPage,
            @RequestParam(defaultValue = "10") int pageSize) {
        return noticeService.selectByPage(currentPage, pageSize);
    }

    @GetMapping("/{id}")
    public RESP getById(@PathVariable Integer id) {
        return noticeService.selectById(id);
    }

    @PostMapping
    public RESP add(@RequestBody Notice notice) {
        return noticeService.addNotice(notice);
    }

    @PutMapping("/{id}")
    public RESP update(@PathVariable Integer id, @RequestBody Notice notice) {
        notice.setId(id);
        return noticeService.updateNotice(notice);
    }

    @DeleteMapping("/{id}")
    public RESP delete(@PathVariable Integer id) {
        return noticeService.deleteNotice(id);
    }

    @PostMapping("/{id}/publish")
    public RESP publish(@PathVariable Integer id) {
        return noticeService.publishNotice(id);
    }

    @GetMapping("/emp/{empNumber}")
    public RESP getByEmpNumber(@PathVariable Integer empNumber) {
        return noticeService.getNoticesByEmpNumber(empNumber);
    }

    @GetMapping("/emp/{empNumber}/unread")
    public RESP getUnreadByEmpNumber(@PathVariable Integer empNumber) {
        return noticeService.getUnreadNoticesByEmpNumber(empNumber);
    }

    @PostMapping("/{id}/read/{empNumber}")
    public RESP markAsRead(@PathVariable Integer id, @PathVariable Integer empNumber) {
        return noticeService.markAsRead(id, empNumber);
    }
}
