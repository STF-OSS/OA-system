package com.oa2.service;

import com.oa2.pojo.LeaveApply;
import com.oa2.util.RESP;

public interface LeaveApplyService {

    RESP addLeaveApply(LeaveApply leaveApply);

    RESP getLeaveByEmpNumber(int number);

    int countApprovedLeaveByDate(String date);

}