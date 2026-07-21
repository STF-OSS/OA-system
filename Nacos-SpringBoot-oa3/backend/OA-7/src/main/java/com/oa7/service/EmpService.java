package com.oa7.service;

import com.oa7.pojo.Emp;
import com.oa7.pojo.Department;
import com.oa7.pojo.Duty;
import com.oa7.util.RESP;

import java.util.List;

/**
 * @name: chenle
 * @Date: 2021/12/3 14:44
 * @Author: IAO
 * @Description: 员工管理服务接口
 */
public interface EmpService {

    RESP selectByPage(int currentPage, int pageSize);

    RESP searchByName(String name, int currentPage, int pageSize);

    RESP addEmp(Emp emp);

    RESP updateEmp(Emp emp);

    RESP deleteEmp(int number);

    List<Department> getDeptData();

    List<Duty> getDutyData();

    Emp selectByEmpNumber(int number);
}
