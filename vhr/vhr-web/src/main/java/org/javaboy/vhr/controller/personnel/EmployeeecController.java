package org.javaboy.vhr.controller.personnel;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.javaboy.vhr.employee.service.IEmployeeService;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.RespPageBean;
import org.javaboy.vhr.system.entity.Employeeec;
import org.javaboy.vhr.system.service.IEmployeeecService;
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
 * 员工奖惩管理。
 * 类前缀 /personnel/ec 与 menu.url 的 /personnel/ec/** 对应，走权限校验。
 * Controller 只负责收参、调 Service、返回；校验与写库在 Service 中完成。
 */
@RestController
@RequestMapping("/personnel/ec")
public class EmployeeecController {

    @Autowired
    IEmployeeecService employeeecService;

    @Autowired
    IEmployeeService employeeService;

    /** 分页查询奖惩记录，可按员工 id / 姓名 / 工号筛选 */
    @GetMapping
    public RespPageBean getEmployeeecByPage(@RequestParam(defaultValue = "1") Integer page,
                                            @RequestParam(defaultValue = "10") Integer size,
                                            @RequestParam(required = false) Integer eid,
                                            @RequestParam(required = false) String name) {
        IPage<Employeeec> result = employeeecService.getEmployeeecByPage(page, size, eid, name);
        return new RespPageBean(result.getTotal(), result.getRecords());
    }

    /** 下拉框用：查询全部员工 */
    @GetMapping("/employees")
    public RespBean getAllEmployees() {
        return RespBean.ok(null, employeeService.list());
    }

    /** 新增奖惩记录 */
    @PostMapping
    public RespBean addEmployeeec(@RequestBody Employeeec employeeec) {
        return employeeecService.addEmployeeec(employeeec);
    }

    /** 更新奖惩记录 */
    @PutMapping
    public RespBean updateEmployeeec(@RequestBody Employeeec employeeec) {
        return employeeecService.updateEmployeeec(employeeec);
    }

    /** 删除奖惩记录 */
    @DeleteMapping("/{id}")
    public RespBean deleteEmployeeecById(@PathVariable Integer id) {
        return employeeecService.deleteEmployeeecById(id);
    }
}
