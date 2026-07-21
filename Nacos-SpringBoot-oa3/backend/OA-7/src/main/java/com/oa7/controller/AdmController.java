package com.oa7.controller;

import com.oa7.service.AdmService;
import com.oa7.pojo.Admin;
import com.oa7.util.RESP;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;

/**
 * 管理员端 - 管理员认证控制器
 */
@RestController
@RequestMapping("/auth")
@CrossOrigin
public class AdmController {

    @Autowired
    private AdmService admService;

    /**
     * 管理员登录
     */
    @PostMapping("/login")
    public RESP login(@RequestBody Admin admin, HttpSession session) {
        System.out.println("管理员登录请求: " + admin.getName());
        return admService.adminLogin(admin, session);
    }

    /**
     * 获取当前登录管理员信息
     */
    @GetMapping("/profile")
    public RESP getProfile(HttpSession session) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            return RESP.error("未登录");
        }
        return RESP.ok(admin);
    }
}
