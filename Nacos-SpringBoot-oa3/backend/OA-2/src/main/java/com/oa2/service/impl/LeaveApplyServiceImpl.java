package com.oa2.service.impl;

import com.oa2.dao.LeaveApplyDao;
import com.oa2.pojo.LeaveApply;
import com.oa2.service.LeaveApplyService;
import com.oa2.util.RESP;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service("leaveApplyService")
public class LeaveApplyServiceImpl implements LeaveApplyService {

    @Autowired
    private LeaveApplyDao leaveApplyDao;


    private String formatDateStr(String dateStr) {
        if (dateStr == null) {
            return null;
        }
        if (dateStr.contains("T")) {
            return dateStr.substring(0, 10);
        }
        if (dateStr.length() > 10) {
            return dateStr.substring(0, 10);
        }
        return dateStr;
    }

    @Override
    public RESP addLeaveApply(LeaveApply leaveApply) {
        try {
            leaveApply.setStartDate(formatDateStr(leaveApply.getStartDate()));
            leaveApply.setEndDate(formatDateStr(leaveApply.getEndDate()));
            
            int result = leaveApplyDao.addLeaveApply(leaveApply);
            if (result > 0) {
                return RESP.ok(null, "请假申请提交成功");
            }
            return RESP.error("提交失败");
        } catch (Exception e) {
            e.printStackTrace();
            return RESP.error("提交失败：" + e.getMessage());
        }
    }

    @Override
    public RESP getLeaveByEmpNumber(int number) {
        try {
            List<LeaveApply> list = leaveApplyDao.getLeaveByEmpNumber(number);
            return RESP.ok(list);
        } catch (Exception e) {
            e.printStackTrace();
            return RESP.error("查询失败");
        }
    }

    @Override
    public int countApprovedLeaveByDate(String dateStr) {
        try {
            String formattedDate = formatDateStr(dateStr);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date date = sdf.parse(formattedDate);
            return leaveApplyDao.countApprovedLeaveByDate(date);
        } catch (ParseException e) {
            e.printStackTrace();
            return 0;
        }
    }
}