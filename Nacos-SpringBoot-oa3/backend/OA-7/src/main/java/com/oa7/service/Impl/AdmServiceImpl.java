package com.oa7.service.Impl;

import com.oa7.service.AdmService;
import com.oa7.dao.AdmDao;
import com.oa7.pojo.Admin;
import com.oa7.util.RESP;
import com.liuvei.common.SysFun;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

/**
 * @name: chenle
 * @Date: 2021/12/3 14:47
 * @Author: IAO
 * @Description: ...
 */
@Service
public class AdmServiceImpl implements AdmService {

    @Autowired
    private AdmDao admDao;

    @Override
    public RESP adminLogin(Admin admin, HttpSession session) {
        if (admin == null || SysFun.isNullOrEmpty(admin.getName()) || SysFun.isNullOrEmpty(admin.getPwd())) {
            return RESP.error("用户名或密码不能为空");
        }
        
        Admin dbAdmin = admDao.selectByName(admin);
        if (dbAdmin == null) {
            System.out.println("管理员登录失败：用户名不存在");
            return RESP.error("用户名不存在");
        }
        
        String inputPasswordMd5 = SysFun.md5(admin.getPwd());
        System.out.println("管理员登录：数据库密码=" + dbAdmin.getPwd() + ", 输入密码=" + admin.getPwd() + ", MD5后=" + inputPasswordMd5);
        
        if (!dbAdmin.getPwd().equals(inputPasswordMd5)) {
            System.out.println("管理员登录失败：密码不匹配");
            return RESP.error("密码错误");
        }
        
        System.out.println("管理员登录：密码匹配成功");
        session.setAttribute("admin", dbAdmin);
        System.out.println("管理员登录：Session已设置，admin=" + dbAdmin.getName());
        
        Map<String, Object> data = new HashMap<>();
        data.put("name", dbAdmin.getName());
        return RESP.ok(data, "登录成功");
    }
}
