package com.oa2.controller;

import com.oa2.pojo.Emp;
import com.oa2.util.RESP;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import javax.servlet.http.HttpSession;
import java.util.Map;

@RestController
@RequestMapping("/notices")
@CrossOrigin
public class NoticeController {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${admin.service.url:http://localhost:8087}")
    private String adminServiceUrl;

    @GetMapping
    public RESP getNotices(HttpSession session) {
        Emp emp = (Emp) session.getAttribute("emp");
        if (emp == null) {
            return RESP.error(401, "请先登录");
        }
        try {
            String url = adminServiceUrl + "/api/v1/admin/notices/emp/" + emp.getNumber();
            return restTemplate.getForObject(url, RESP.class);
        } catch (Exception e) {
            return RESP.error("获取公告失败");
        }
    }

    @GetMapping("/unread")
    public RESP getUnreadNotices(HttpSession session) {
        Emp emp = (Emp) session.getAttribute("emp");
        if (emp == null) {
            return RESP.error(401, "请先登录");
        }
        try {
            String url = adminServiceUrl + "/api/v1/admin/notices/emp/" + emp.getNumber() + "/unread";
            System.out.println("OA-2 NoticeController: 调用OA-7接口: " + url);
            RESP resp = restTemplate.getForObject(url, RESP.class);
            System.out.println("OA-2 NoticeController: OA-7返回: " + (resp != null ? resp.getCode() : "null"));
            return resp;
        } catch (Exception e) {
            System.out.println("OA-2 NoticeController: 调用失败 - " + e.getMessage());
            e.printStackTrace();
            return RESP.error("获取未读公告失败: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/read")
    public RESP markAsRead(@PathVariable Integer id, HttpSession session) {
        Emp emp = (Emp) session.getAttribute("emp");
        if (emp == null) {
            return RESP.error(401, "请先登录");
        }
        try {
            String url = adminServiceUrl + "/api/v1/admin/notices/" + id + "/read/" + emp.getNumber();
            return restTemplate.postForObject(url, null, RESP.class);
        } catch (Exception e) {
            return RESP.error("标记已读失败");
        }
    }
}
