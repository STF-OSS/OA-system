package com.oa7.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.oa7.pojo.Department;
import com.oa7.pojo.Duty;
import com.oa7.util.JediPoolUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import redis.clients.jedis.Jedis;

import java.util.ArrayList;
import java.util.List;

@Service
public class CacheService {

    private static final String DEPT_CACHE_KEY = "oa:dept:list";
    private static final String DUTY_CACHE_KEY = "oa:duty:list";

    @Autowired
    private JediPoolUtil jediPoolUtil;

    public List<Department> getDeptCache() {
        try (Jedis jedis = jediPoolUtil.getJedis()) {
            String json = jedis.get(DEPT_CACHE_KEY);
            if (json != null && !json.isEmpty()) {
                return JSON.parseArray(json, Department.class);
            }
        }
        return null;
    }

    public void setDeptCache(List<Department> deptList) {
        try (Jedis jedis = jediPoolUtil.getJedis()) {
            String json = JSON.toJSONString(deptList);
            jedis.set(DEPT_CACHE_KEY, json);
        }
    }

    public void clearDeptCache() {
        try (Jedis jedis = jediPoolUtil.getJedis()) {
            jedis.del(DEPT_CACHE_KEY);
        }
    }

    public List<Duty> getDutyCache() {
        try (Jedis jedis = jediPoolUtil.getJedis()) {
            String json = jedis.get(DUTY_CACHE_KEY);
            if (json != null && !json.isEmpty()) {
                return JSON.parseArray(json, Duty.class);
            }
        }
        return null;
    }

    public void setDutyCache(List<Duty> dutyList) {
        try (Jedis jedis = jediPoolUtil.getJedis()) {
            String json = JSON.toJSONString(dutyList);
            jedis.set(DUTY_CACHE_KEY, json);
        }
    }

    public void clearDutyCache() {
        try (Jedis jedis = jediPoolUtil.getJedis()) {
            jedis.del(DUTY_CACHE_KEY);
        }
    }
}