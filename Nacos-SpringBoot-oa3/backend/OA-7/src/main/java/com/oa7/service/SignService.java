package com.oa7.service;

import com.oa7.pojo.Sign;
import com.oa7.util.RESP;

import javax.servlet.http.HttpSession;

/**
 * @name: chenle
 * @Date: 2021/12/3 14:44
 * @Author: IAO
 * @Description: ...
 */
public interface SignService {
    //考勤情况汇总
    public RESP getDailyStatistics(int currentPage, int pageSize);

    //指定日期考勤详情
    public RESP getDailyDetails(String date);

    //今日签到人数统计
    public RESP getTodaySignedCount();

    //近五日签到统计图表数据（ECharts格式）
    public RESP getStatisticsChart();

    //按条件分页查询员工签到记录（早签）
    public RESP searchSignRecords(String date, Integer number, String deptName, String state, int currentPage, int pageSize);

}
