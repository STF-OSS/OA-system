package com.oa7.service.Impl;

import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.oa7.pojo.Department;
import com.oa7.pojo.Duty;
import com.oa7.service.EmpService;
import com.oa7.service.CacheService;
import com.oa7.dao.EmpDao;
import com.oa7.pojo.Emp;
import com.oa7.util.JediPoolUtil;
import com.oa7.util.RESP;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import redis.clients.jedis.Jedis;
import java.util.List;


/**
 * @name: chenle
 * @Date: 2021/12/3 14:57
 * @Author: IAO
 * @Description: ...
 */
@Service
public class EmpServiceImpl implements EmpService {

    @Autowired
    private EmpDao empDao;

    @Autowired
    private CacheService cacheService;

    @Override
    public RESP selectByPage(int currentPage, int pageSize) {
        PageHelper.startPage(currentPage, pageSize);
        List<Emp> list = empDao.selectByPageHelper();
        PageInfo<Emp> pageInfo = new PageInfo<>(list);
        return RESP.ok(pageInfo.getList(), currentPage, (int) pageInfo.getTotal());
    }

    @Override
    public RESP searchByName(String name, int currentPage, int pageSize) {
        PageHelper.startPage(currentPage, pageSize);
        List<Emp> list = empDao.searchByName(name);
        PageInfo<Emp> pageInfo = new PageInfo<>(list);
        return RESP.ok(pageInfo.getList(), currentPage, (int) pageInfo.getTotal());
    }

    @Override
    public RESP addEmp(Emp emp) {
        int count = empDao.addEmp(emp);
        if (count > 0) {
            return RESP.ok("添加成功");
        }
        return RESP.error("添加失败");
    }

    @Override
    public RESP updateEmp(Emp emp) {
        int count = empDao.updateEmp(emp);
        if (count > 0) {
            return RESP.ok("修改成功");
        }
        return RESP.error("修改失败");
    }

    @Override
    public RESP deleteEmp(int number) {
        Emp emp = new Emp();
        emp.setNumber(number);
        int deleteCount = empDao.deleteEmp(emp);
        if (deleteCount > 0) {
            empDao.deleteEmpSignByNumber(emp);
            return RESP.ok("删除成功");
        }
        return RESP.error("删除失败");
    }

    @Override
    public List<Department> getDeptData() {
        List<Department> deptList = cacheService.getDeptCache();
        if (deptList != null && !deptList.isEmpty()) {
            return deptList;
        }
        deptList = empDao.getDeptData();
        if (deptList != null && !deptList.isEmpty()) {
            cacheService.setDeptCache(deptList);
        }
        return deptList;
    }

    @Override
    public List<Duty> getDutyData() {
        List<Duty> dutyList = cacheService.getDutyCache();
        if (dutyList != null && !dutyList.isEmpty()) {
            return dutyList;
        }
        dutyList = empDao.getDutyData();
        if (dutyList != null && !dutyList.isEmpty()) {
            cacheService.setDutyCache(dutyList);
        }
        return dutyList;
    }

    @Override
    public Emp selectByEmpNumber(int number) {
        return empDao.selectByEmpNumber(number);
    }
}
