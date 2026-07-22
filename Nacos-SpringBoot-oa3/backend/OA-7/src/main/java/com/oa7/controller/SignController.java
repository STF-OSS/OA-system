package com.oa7.controller;

import com.oa7.service.Impl.SignServiceElasticsearchImpl;
import com.oa7.util.RESP;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.oa7.service.SignService;
/**
 * 管理员端 - 考勤管理控制器（使用Elasticsearch）
 */
@RestController
@RequestMapping("/attendance")
@CrossOrigin
public class SignController {

    @Autowired
    private SignService signService;

    /**
     * 获取每日考勤统计列表（ES查询）
     */
    @GetMapping("/daily-statistics")
    public RESP getDailyStatistics(
            @RequestParam(defaultValue = "1") Integer currentPage,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return signService.getDailyStatistics(currentPage, pageSize);
    }

    /**
     * 获取指定日期的考勤详情（ES查询）
     */
    @GetMapping("/daily-details")
    public RESP getDailyDetails(@RequestParam String date) {
        return signService.getDailyDetails(date);
    }

    /**
     * 获取今日签到人数统计（ES查询）
     */
    @GetMapping("/today/signed")
    public RESP getTodaySignedCount() {
        return signService.getTodaySignedCount();
    }

    /**
     * 获取近五日签到统计图表数据（ECharts格式）
     */
    @GetMapping("/statistics/chart")
    public RESP getStatisticsChart() {
        return signService.getStatisticsChart();
    }
    
    /**
     * 按条件分页查询员工签到记录（早签）
     */
    @GetMapping("/search")
    public RESP searchSignRecords(
            @RequestParam(required = false) String date,
            @RequestParam(required = false) Integer number,
            @RequestParam(required = false) String deptName,
            @RequestParam(required = false) String state,
            @RequestParam(defaultValue = "1") Integer currentPage,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return signService.searchSignRecords(date, number, deptName, state, currentPage, pageSize);
    }
    
}
