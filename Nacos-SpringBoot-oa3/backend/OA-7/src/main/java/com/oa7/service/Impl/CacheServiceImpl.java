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
        Jedis jedis = null;
        try {
            jedis = jediPoolUtil.getJedis();
            if (jedis != null) {
                String json = jedis.get(DEPT_CACHE_KEY);
                if (json != null && !json.isEmpty()) {
                    return JSON.parseArray(json, Department.class);
                }
            }
        } catch (Exception e) {
            System.err.println("CacheServiceImpl: 获取部门缓存失败 - " + e.getMessage());
        } finally {
            if (jedis != null) {
                try {
                    jedis.close();
                } catch (Exception e) {
                    System.err.println("CacheServiceImpl: 关闭Redis连接失败 - " + e.getMessage());
                }
            }
        }
        return null;
    }

    @Override
    public void setDeptCache(List<Department> deptList) {
         Jedis jedis = null;
        try {
            jedis = jediPoolUtil.getJedis();
            if (jedis != null) {
                String json = JSON.toJSONString(deptList);
                jedis.set(DEPT_CACHE_KEY, json);
            }
        } catch (Exception e) {
            System.err.println("CacheServiceImpl: 设置部门缓存失败 - " + e.getMessage());
        } finally {
            if (jedis != null) {
                try {
                    jedis.close();
                } catch (Exception e) {
                    System.err.println("CacheServiceImpl: 关闭Redis连接失败 - " + e.getMessage());
                }
            }
        }
    }

    @Override
    public void clearDeptCache() {
        Jedis jedis = null;
        try {
            jedis = jediPoolUtil.getJedis();
            if (jedis != null) {
                jedis.del(DEPT_CACHE_KEY);
            }
        } catch (Exception e) {
            System.err.println("CacheServiceImpl: 清除部门缓存失败 - " + e.getMessage());
        } finally {
            if (jedis != null) {
                try {
                    jedis.close();
                } catch (Exception e) {
                    System.err.println("CacheServiceImpl: 关闭Redis连接失败 - " + e.getMessage());
                }
            }
        }
    }

    @Override
    public List<Duty> getDutyCache() {
        Jedis jedis = null;
        try {
            jedis = jediPoolUtil.getJedis();
            if (jedis != null) {
                String json = jedis.get(DUTY_CACHE_KEY);
                if (json != null && !json.isEmpty()) {
                    return JSON.parseArray(json, Duty.class);
                }
            }
        } catch (Exception e) {
            System.err.println("CacheServiceImpl: 获取职务缓存失败 - " + e.getMessage());
        } finally {
            if (jedis != null) {
                try {
                    jedis.close();
                } catch (Exception e) {
                    System.err.println("CacheServiceImpl: 关闭Redis连接失败 - " + e.getMessage());
                }
            }
        }
        return null;
    }

    @Override
    public void setDutyCache(List<Duty> dutyList) {
        Jedis jedis = null;
        try {
            jedis = jediPoolUtil.getJedis();
            if (jedis != null) {
                String json = JSON.toJSONString(dutyList);
                jedis.set(DUTY_CACHE_KEY, json);
            }
        } catch (Exception e) {
            System.err.println("CacheServiceImpl: 设置职务缓存失败 - " + e.getMessage());
        } finally {
            if (jedis != null) {
                try {
                    jedis.close();
                } catch (Exception e) {
                    System.err.println("CacheServiceImpl: 关闭Redis连接失败 - " + e.getMessage());
                }
            }
        }
    }

    @Override
    public void clearDutyCache() {
        Jedis jedis = null;
        try {
            jedis = jediPoolUtil.getJedis();
            if (jedis != null) {
                jedis.del(DUTY_CACHE_KEY);
            }
        } catch (Exception e) {
            System.err.println("CacheServiceImpl: 清除职务缓存失败 - " + e.getMessage());
        } finally {
            if (jedis != null) {
                try {
                    jedis.close();
                } catch (Exception e) {
                    System.err.println("CacheServiceImpl: 关闭Redis连接失败 - " + e.getMessage());
                }
            }
        }
    }
}
