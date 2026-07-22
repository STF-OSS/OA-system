package com.oa7.service.Impl;


import com.alibaba.fastjson.JSON;
import com.oa7.pojo.Department;
import com.oa7.pojo.Duty;
import com.oa7.service.CacheService;
import com.oa7.util.JediPoolUtil;

import redis.clients.jedis.Jedis;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CacheServiceImpl implements CacheService {
    private static final String DEPT_CACHE_KEY = "oa:dept:list";
    private static final String DUTY_CACHE_KEY = "oa:duty:list";

    @Autowired
    private JediPoolUtil jediPoolUtil;

    @Override
    public List<Department> getDeptCache() {
        try (Jedis jedis = jediPoolUtil.getJedis()) {
            String json = jedis.get(DEPT_CACHE_KEY);
            if (json != null && !json.isEmpty()) {
                return JSON.parseArray(json, Department.class);
            }
        }
        return null;
    }

    @Override
    public void setDeptCache(List<Department> deptList) {
        try (Jedis jedis = jediPoolUtil.getJedis()) {
            String json = JSON.toJSONString(deptList);
            jedis.set(DEPT_CACHE_KEY, json);
        }
    }

    @Override
    public void clearDeptCache() {
        try (Jedis jedis = jediPoolUtil.getJedis()) {
            jedis.del(DEPT_CACHE_KEY);
        }
    }

    @Override
    public List<Duty> getDutyCache() {
        try (Jedis jedis = jediPoolUtil.getJedis()) {
            String json = jedis.get(DUTY_CACHE_KEY);
            if (json != null && !json.isEmpty()) {
                return JSON.parseArray(json, Duty.class);
            }
        }
        return null;
    }

    @Override
    public void setDutyCache(List<Duty> dutyList) {
        try (Jedis jedis = jediPoolUtil.getJedis()) {
            String json = JSON.toJSONString(dutyList);
            jedis.set(DUTY_CACHE_KEY, json);
        }
    }

    @Override
    public void clearDutyCache() {
        try (Jedis jedis = jediPoolUtil.getJedis()) {
            jedis.del(DUTY_CACHE_KEY);
        }
    }
}
