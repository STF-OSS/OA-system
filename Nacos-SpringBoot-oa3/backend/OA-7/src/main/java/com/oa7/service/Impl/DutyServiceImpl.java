package com.oa7.service.Impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.oa7.pojo.Department;
import com.oa7.service.DutyService;
import com.oa7.service.CacheService;
import com.oa7.dao.DutyDao;
import com.oa7.pojo.Duty;
import com.oa7.util.RESP;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @name: chenle
 * @Date: 2021/12/3 16:07
 * @Author: IAO
 * @Description: ...
 */
@Service
public class DutyServiceImpl implements DutyService {

    @Autowired
    private DutyDao dutyDao;

    @Autowired
    private CacheService cacheService;

    @Override
    public RESP selectByPage(int currentPage, int pageSize) {
        PageHelper.startPage(currentPage, pageSize);
        List<Duty> list = dutyDao.selectByPageHelper();
        PageInfo<Duty> pageInfo = new PageInfo<>(list);
        return RESP.ok(pageInfo.getList(), currentPage, (int) pageInfo.getTotal());
    }

    @Override
    public RESP addDuty(Duty duty) {
        int count = dutyDao.addDuty(duty);
        if (count > 0) {
            cacheService.clearDutyCache();
            return RESP.ok("添加成功");
        }
        return RESP.error("添加失败");
    }

    @Override
    public RESP updateDuty(Duty duty) {
        int count = dutyDao.updateDutyNameById(duty);
        if (count > 0) {
            cacheService.clearDutyCache();
            return RESP.ok("修改成功");
        }
        return RESP.error("修改失败");
    }
}
