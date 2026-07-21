package com.oa7.dao;

import com.oa7.pojo.LeaveApply;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
@Mapper
public interface LeaveApplyDao {

    @Select("SELECT id, number, name, leave_type as leaveType, DATE_FORMAT(start_date, '%Y-%m-%d') as startDate, " +
            "DATE_FORMAT(end_date, '%Y-%m-%d') as endDate, days, reason, status, create_time as createTime, update_time as updateTime " +
            "FROM day.leave_apply WHERE status = #{status} ORDER BY create_time DESC")
    List<LeaveApply> getLeaveByStatus(String status);

    @Select("SELECT id, number, name, leave_type as leaveType, DATE_FORMAT(start_date, '%Y-%m-%d') as startDate, " +
            "DATE_FORMAT(end_date, '%Y-%m-%d') as endDate, days, reason, status, create_time as createTime, update_time as updateTime " +
            "FROM day.leave_apply ORDER BY create_time DESC")
    List<LeaveApply> getAllLeave();

    @Update("UPDATE day.leave_apply SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Integer id, @Param("status") String status);

    @Delete("DELETE FROM day.leave_apply WHERE id = #{id}")
    int deleteLeaveApply(Integer id);

    @Select("SELECT COUNT(DISTINCT number) FROM day.leave_apply " +
            "WHERE status = 'approved' AND start_date <= #{date} AND end_date >= #{date}")
    int countApprovedLeaveByDate(Date date);

    /**
     * 批量查询指定日期区间内处于 approved 状态的请假记录。
     * 一次 SQL 拉回与 [minDate, maxDate] 区间有交集的所有请假数据，
     * 避免按天循环调用 countApprovedLeaveByDate 产生 N 次往返。
     *
     * 返回字段：
     *   - number      员工工号
     *   - startDate   请假开始日期（yyyy-MM-dd）
     *   - endDate     请假结束日期（yyyy-MM-dd）
     *
     * 调用方需在内存中按目标日期聚合得到"每个日期对应的已批准请假人数"。
     */
    @Select("SELECT number, " +
            "DATE_FORMAT(start_date, '%Y-%m-%d') AS startDate, " +
            "DATE_FORMAT(end_date,   '%Y-%m-%d') AS endDate " +
            "FROM day.leave_apply " +
            "WHERE status = 'approved' " +
            "  AND start_date <= #{maxDate} " +
            "  AND end_date   >= #{minDate}")
    List<LeaveApply> selectApprovedLeaveInRange(@Param("minDate") Date minDate,
                                                @Param("maxDate") Date maxDate);

    @Select("SELECT id, number, name, leave_type as leaveType, DATE_FORMAT(start_date, '%Y-%m-%d') as startDate, " +
            "DATE_FORMAT(end_date, '%Y-%m-%d') as endDate, days, reason, status, create_time as createTime, update_time as updateTime " +
            "FROM day.leave_apply WHERE id = #{id}")
    LeaveApply getLeaveById(Integer id);
}