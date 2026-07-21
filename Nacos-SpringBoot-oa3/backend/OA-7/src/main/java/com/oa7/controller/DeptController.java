package com.oa7.controller;

import com.oa7.service.DeptService;
import com.oa7.pojo.Department;
import com.oa7.util.RESP;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员端 - 部门管理控制器
 */
@RestController
@RequestMapping("/departments")
@CrossOrigin
public class DeptController {

    @Autowired
    private DeptService deptService;

    /**
     * 分页查询部门列表
     */
    @GetMapping
    public RESP selectByPage(
            @RequestParam(defaultValue = "1") Integer currentPage,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return deptService.selectByPage(currentPage, pageSize);
    }

    /**
     * 添加部门
     */
    @PostMapping
    public RESP addDept(@RequestBody Department department) {
        return deptService.addDept(department);
    }

    /**
     * 更新部门信息
     */
    @PutMapping("/{dept_id}")
    public RESP updateDept(@PathVariable Integer dept_id, @RequestBody Department department) {
        department.setDept_id(dept_id);
        return deptService.updateDept(department);
    }
}
