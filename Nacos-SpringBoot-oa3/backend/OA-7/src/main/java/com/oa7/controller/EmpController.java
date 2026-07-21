package com.oa7.controller;

import com.oa7.pojo.Emp;
import com.oa7.pojo.Department;
import com.oa7.pojo.Duty;
import com.oa7.service.EmpService;
import com.oa7.util.RESP;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理员端 - 员工管理控制器
 */
@RestController
@RequestMapping("/employees")
@CrossOrigin
public class EmpController {

    @Autowired
    private EmpService empService;

    /**
     * 分页查询员工列表（支持姓名搜索）
     */
    @GetMapping
    public RESP selectByPage(
            @RequestParam(defaultValue = "1") Integer currentPage,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name) {
        if (name != null && !name.trim().isEmpty()) {
            return empService.searchByName(name.trim(), currentPage, pageSize);
        }
        return empService.selectByPage(currentPage, pageSize);
    }

    /**
     * 添加员工
     */
    @PostMapping
    public RESP addEmp(@RequestBody Emp emp) {
        return empService.addEmp(emp);
    }

    /**
     * 更新员工信息
     */
    @PutMapping("/{number}")
    public RESP updateEmp(@PathVariable Integer number, @RequestBody Emp emp) {
        emp.setNumber(number);
        return empService.updateEmp(emp);
    }

    /**
     * 删除员工
     */
    @DeleteMapping("/{number}")
    public RESP deleteEmp(@PathVariable Integer number) {
        return empService.deleteEmp(number);
    }

    /**
     * 获取部门列表
     */
    @GetMapping("/departments")
    public RESP getDeptData() {
        List<Department> deptList = empService.getDeptData();
        return RESP.ok(deptList);
    }

    /**
     * 获取职务列表
     */
    @GetMapping("/duties")
    public RESP getDutyData() {
        List<Duty> dutyList = empService.getDutyData();
        return RESP.ok(dutyList);
    }
}
