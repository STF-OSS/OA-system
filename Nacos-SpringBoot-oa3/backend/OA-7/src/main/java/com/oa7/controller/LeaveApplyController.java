package com.oa7.controller;

import com.oa7.service.LeaveApplyService;
import com.oa7.util.RESP;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/leave-apply")
@CrossOrigin
public class LeaveApplyController {

    @Autowired
    private LeaveApplyService leaveApplyService;

    @GetMapping("/pending")
    public RESP getPendingLeave() {
        return leaveApplyService.getPendingLeave();
    }

    @GetMapping
    public RESP getAllLeave() {
        return leaveApplyService.getAllLeave();
    }

    @PutMapping("/approve/{id}")
    public RESP approveLeave(@PathVariable Integer id) {
        return leaveApplyService.approveLeave(id);
    }

    @PutMapping("/reject/{id}")
    public RESP rejectLeave(@PathVariable Integer id) {
        return leaveApplyService.rejectLeave(id);
    }

    @DeleteMapping("/{id}")
    public RESP deleteLeaveApply(@PathVariable Integer id) {
        return leaveApplyService.deleteLeaveApply(id);
    }

    @GetMapping("/approved-count")
    public RESP countApprovedLeaveByDate(@RequestParam String date) {
        int count = leaveApplyService.countApprovedLeaveByDate(date);
        return RESP.ok(count);
    }
}