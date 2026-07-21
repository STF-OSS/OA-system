package com.oa7.service.Impl;

import com.oa7.dao.DeptDao;
import com.oa7.dao.EmpDao;
import com.oa7.dao.SignDao;
import com.oa7.service.DashboardService;
import com.oa7.util.RESP;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service("dashboardService")
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private EmpDao empDao;

    @Autowired
    private DeptDao deptDao;

    @Autowired
    private SignDao signDao;

    @Override
    public RESP getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("employeeCount", empDao.countUser());
        stats.put("departmentCount", deptDao.countDept());
        stats.put("todaySigned", signDao.countByState("已签到"));
        stats.put("todayUnsigned", signDao.countByState("未签到"));
        return RESP.ok(stats);
    }
}