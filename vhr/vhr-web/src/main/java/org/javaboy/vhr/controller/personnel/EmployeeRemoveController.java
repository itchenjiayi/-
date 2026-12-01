package org.javaboy.vhr.controller.personnel;

import org.javaboy.vhr.employee.service.IEmployeeService;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.RespPageBean;
import org.javaboy.vhr.system.entity.EmployeeRemove;
import org.javaboy.vhr.system.service.IDepartmentService;
import org.javaboy.vhr.system.service.IEmployeeRemoveService;
import org.javaboy.vhr.system.service.IJoblevelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 员工调动管理，对应菜单 /personnel/remove。
 * Controller 只负责收参、调 Service、返回；校验与写库在 Service 中完成。
 */
@RestController
@RequestMapping("/personnel/remove")
public class EmployeeRemoveController {

    @Autowired
    IEmployeeRemoveService employeeRemoveService;

    @Autowired
    IEmployeeService employeeService;

    @Autowired
    IDepartmentService departmentService;

    @Autowired
    IJoblevelService joblevelService;

    /** 分页查询调动记录，可按员工 id / 姓名 / 工号筛选 */
    @GetMapping
    public RespPageBean getEmployeeRemoveByPage(@RequestParam(defaultValue = "1") Integer page,
                                                @RequestParam(defaultValue = "10") Integer size,
                                                @RequestParam(required = false) Integer eid,
                                                @RequestParam(required = false) String name) {
        return employeeRemoveService.getEmployeeRemoveByPage(page, size, eid, name);
    }

    /** 下拉框用：查询全部员工 */
    @GetMapping("/employees")
    public RespBean getAllEmployees() {
        return RespBean.ok(null, employeeService.list());
    }

    /** 下拉框用：查询全部部门 */
    @GetMapping("/departments")
    public RespBean getAllDepartments() {
        return RespBean.ok(null, departmentService.list());
    }

    /** 下拉框用：查询全部职称 */
    @GetMapping("/joblevels")
    public RespBean getAllJoblevels() {
        return RespBean.ok(null, joblevelService.list());
    }

    /** 新增调动记录 */
    @PostMapping
    public RespBean addEmployeeRemove(@RequestBody EmployeeRemove employeeRemove) {
        return employeeRemoveService.addEmployeeRemove(employeeRemove);
    }

    /** 更新调动记录 */
    @PutMapping
    public RespBean updateEmployeeRemove(@RequestBody EmployeeRemove employeeRemove) {
        return employeeRemoveService.updateEmployeeRemove(employeeRemove);
    }

    /** 删除调动记录 */
    @DeleteMapping("/{id}")
    public RespBean deleteEmployeeRemoveById(@PathVariable Integer id) {
        return employeeRemoveService.deleteEmployeeRemoveById(id);
    }
}
