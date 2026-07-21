package com.oa2.controller;

import com.oa2.pojo.LeaveApply;
import com.oa2.service.LeaveApplyService;
import com.oa2.util.RESP;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/leave-apply")
@CrossOrigin
public class LeaveApplyController {

    @Autowired
    private LeaveApplyService leaveApplyService;

    @PostMapping
    public RESP addLeaveApply(@RequestBody LeaveApply leaveApply) {
        return leaveApplyService.addLeaveApply(leaveApply);
    }

    @GetMapping("/my-leave")
    public RESP getLeaveByEmpNumber(@RequestParam int number) {
        return leaveApplyService.getLeaveByEmpNumber(number);
    }

    @GetMapping("/approved-count")
    public RESP countApprovedLeaveByDate(@RequestParam String date) {
        int count = leaveApplyService.countApprovedLeaveByDate(date);
        return RESP.ok(count);
    }
}