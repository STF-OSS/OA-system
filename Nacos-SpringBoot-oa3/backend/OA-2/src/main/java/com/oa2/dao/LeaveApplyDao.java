package com.oa2.dao;

import com.oa2.pojo.LeaveApply;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
@Mapper
public interface LeaveApplyDao {

    @Insert("INSERT INTO day.leave_apply (number, name, leave_type, start_date, end_date, days, reason, status) " +
            "VALUES (#{number}, #{name}, #{leaveType}, STR_TO_DATE(#{startDate}, '%Y-%m-%d'), STR_TO_DATE(#{endDate}, '%Y-%m-%d'), #{days}, #{reason}, 'pending')")
    int addLeaveApply(LeaveApply leaveApply);

    @Select("SELECT id, number, name, leave_type as leaveType, DATE_FORMAT(start_date, '%Y-%m-%d') as startDate, " +
            "DATE_FORMAT(end_date, '%Y-%m-%d') as endDate, days, reason, status, create_time as createTime, update_time as updateTime " +
            "FROM day.leave_apply WHERE number = #{number} ORDER BY create_time DESC")
    List<LeaveApply> getLeaveByEmpNumber(int number);

    @Select("SELECT COUNT(DISTINCT number) FROM day.leave_apply " +
            "WHERE status = 'approved' AND start_date <= #{date} AND end_date >= #{date}")
    int countApprovedLeaveByDate(Date date);
}