package org.javaboy.vhr.controller.salary;

import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.RespPageBean;
import org.javaboy.vhr.salary.service.IEmpsalaryService;
import org.javaboy.vhr.system.service.IDepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 工资表查询，对应菜单 /salary/search。
 */
@RestController
@RequestMapping("/salary/search")
public class SalarySearchController {

    @Autowired
    IEmpsalaryService empsalaryService;

    @Autowired
    IDepartmentService departmentService;

    /** 分页查询工资表，支持按姓名/工号、部门筛选 */
    @GetMapping
    public RespPageBean getSalarySearch(@RequestParam(defaultValue = "1") Integer page,
                                        @RequestParam(defaultValue = "10") Integer size,
                                        @RequestParam(required = false) String name,
                                        @RequestParam(required = false) Integer departmentId) {
        return empsalaryService.getSalarySearch(page, size, name, departmentId);
    }

    /** 下拉框用：查询全部部门 */
    @GetMapping("/departments")
    public RespBean getAllDepartments() {
        return RespBean.ok(null, departmentService.list());
    }
}
