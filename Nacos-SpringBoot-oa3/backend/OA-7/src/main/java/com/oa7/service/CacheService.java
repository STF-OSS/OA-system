package com.oa7.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.oa7.pojo.Department;
import com.oa7.pojo.Duty;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public interface CacheService {

    public List<Department> getDeptCache();

    public void setDeptCache(List<Department> deptList);

    public void clearDeptCache();

    public List<Duty> getDutyCache();

    public void setDutyCache(List<Duty> dutyList);

    public void clearDutyCache();
}