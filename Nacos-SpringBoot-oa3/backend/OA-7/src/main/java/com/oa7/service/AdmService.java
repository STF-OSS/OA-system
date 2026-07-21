package com.oa7.service;

import com.oa7.pojo.Admin;
import com.oa7.util.RESP;

import javax.servlet.http.HttpSession;

/**
 * @name: chenle
 * @Date: 2021/12/3 14:43
 * @Author: IAO
 * @Description: 管理员服务接口
 */
public interface AdmService {

    public RESP adminLogin(Admin admin, HttpSession session);

    
}
