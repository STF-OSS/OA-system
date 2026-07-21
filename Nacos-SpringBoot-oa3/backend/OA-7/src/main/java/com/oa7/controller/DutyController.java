package com.oa7.controller;

import com.oa7.service.DutyService;
import com.oa7.pojo.Duty;
import com.oa7.util.RESP;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员端 - 职务管理控制器
 */
@RestController
@RequestMapping("/duties")
@CrossOrigin
public class DutyController {

    @Autowired
    private DutyService dutyService;

    /**
     * 分页查询职务列表
     */
    @GetMapping
    public RESP selectByPage(
            @RequestParam(defaultValue = "1") Integer currentPage,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return dutyService.selectByPage(currentPage, pageSize);
    }

    /**
     * 添加职务
     */
    @PostMapping
    public RESP addDuty(@RequestBody Duty duty) {
        return dutyService.addDuty(duty);
    }

    /**
     * 更新职务信息
     */
    @PutMapping("/{duty_id}")
    public RESP updateDuty(@PathVariable Integer duty_id, @RequestBody Duty duty) {
        duty.setDuty_id(duty_id);
        return dutyService.updateDuty(duty);
    }
}
