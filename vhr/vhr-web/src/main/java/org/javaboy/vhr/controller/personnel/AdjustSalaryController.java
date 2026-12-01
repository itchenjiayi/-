package org.javaboy.vhr.controller.personnel;

import org.javaboy.vhr.employee.service.IEmployeeService;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.RespPageBean;
import org.javaboy.vhr.system.entity.AdjustSalary;
import org.javaboy.vhr.system.service.IAdjustSalaryService;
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
 * 员工调薪管理，对应菜单 /personnel/salary。
 * Controller 只负责收参、调 Service、返回；校验与写库在 Service 中完成。
 */
@RestController
@RequestMapping("/personnel/salary")
public class AdjustSalaryController {

    @Autowired
    IAdjustSalaryService adjustSalaryService;

    @Autowired
    IEmployeeService employeeService;

    /** 分页查询调薪记录，可按员工 id / 姓名 / 工号筛选 */
    @GetMapping
    public RespPageBean getAdjustSalaryByPage(@RequestParam(defaultValue = "1") Integer page,
                                              @RequestParam(defaultValue = "10") Integer size,
                                              @RequestParam(required = false) Integer eid,
                                              @RequestParam(required = false) String name) {
        return adjustSalaryService.getAdjustSalaryByPage(page, size, eid, name);
    }

    /** 下拉框用：查询全部员工 */
    @GetMapping("/employees")
    public RespBean getAllEmployees() {
        return RespBean.ok(null, employeeService.list());
    }

    /** 新增调薪记录 */
    @PostMapping
    public RespBean addAdjustSalary(@RequestBody AdjustSalary adjustSalary) {
        return adjustSalaryService.addAdjustSalary(adjustSalary);
    }

    /** 更新调薪记录 */
    @PutMapping
    public RespBean updateAdjustSalary(@RequestBody AdjustSalary adjustSalary) {
        return adjustSalaryService.updateAdjustSalary(adjustSalary);
    }

    /** 删除调薪记录 */
    @DeleteMapping("/{id}")
    public RespBean deleteAdjustSalaryById(@PathVariable Integer id) {
        return adjustSalaryService.deleteAdjustSalaryById(id);
    }
}
