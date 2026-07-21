package com.oa7.service;

import com.oa7.util.RESP;

import java.util.List;
import java.util.Map;

public interface LeaveApplyService {

    RESP getPendingLeave();

    RESP getAllLeave();

    RESP approveLeave(Integer id);

    RESP rejectLeave(Integer id);

    RESP deleteLeaveApply(Integer id);

    int countApprovedLeaveByDate(String date);

    /**
     * 批量统计指定日期集合中每一天的"已批准请假人数（distinct 工号）"。
     *
     * 实现思路：先用一次 SQL 拉回与 [minDate, maxDate] 区间有交集的所有 approved 请假记录，
     * 再在内存中按目标日期聚合。原先按天循环调用 DAO 的 N 次 SQL 优化为 1 次。
     *
     * @param dates 待统计的目标日期集合（yyyy-MM-dd）
     * @return key=日期字符串，value=该日期已批准请假人数；未命中的日期不会出现在结果中
     */
    Map<String, Integer> countApprovedLeaveByDateBatch(List<String> dates);
}