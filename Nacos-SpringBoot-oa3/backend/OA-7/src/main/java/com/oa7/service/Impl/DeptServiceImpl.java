package com.oa7.service.Impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.oa7.pojo.Department;
import com.oa7.pojo.Emp;
import com.oa7.service.DeptService;
import com.oa7.service.CacheService;
import com.oa7.dao.DeptDao;
import com.oa7.util.RESP;
import com.oa7.util.JediPoolUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import redis.clients.jedis.Jedis;

import java.util.List;

/**
 * @name: chenle
 * @Date: 2021/12/3 15:58
 * @Author: IAO
 * @Description: ...
 */

@Service
public class DeptServiceImpl implements DeptService {

    @Autowired
    private DeptDao deptDao;

    @Autowired
    private CacheService cacheService;

    @Override
    public RESP selectByPage(int currentPage, int pageSize) {
        PageHelper.startPage(currentPage, pageSize);
        List<Department> list = deptDao.selectByPageHelper();
        PageInfo<Department> pageInfo = new PageInfo<>(list);
        return RESP.ok(pageInfo.getList(), currentPage, (int) pageInfo.getTotal());
    }

    @Override
    public RESP addDept(Department department) {
        int count = deptDao.addDept(department);
        if (count > 0) {
            cacheService.clearDeptCache();
            return RESP.ok("添加成功");
        }
        return RESP.error("添加失败");
    }

    @Override
    public RESP updateDept(Department department) {
        int count = deptDao.updateDeptNameById(department);
        if (count > 0) {
            cacheService.clearDeptCache();
            return RESP.ok("修改成功");
        }
        return RESP.error("修改失败");
    }
}
