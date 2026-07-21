package com.oa7.service;

import com.oa7.pojo.Department;
import com.oa7.util.RESP;

/**
 * @name: chenle
 * @Date: 2021/12/3 14:43
 * @Author: oa5
 * @Description: 部门管理服务接口
 */
public interface DeptService {

    RESP selectByPage(int currentPage, int pageSize);

    RESP addDept(Department department);

    RESP updateDept(Department department);
}
