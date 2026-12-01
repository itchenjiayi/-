package org.javaboy.vhr.controller.employee;

import org.javaboy.vhr.employee.entity.Employee;
import org.javaboy.vhr.employee.service.IEmployeeService;
import org.javaboy.vhr.employee.service.INationService;
import org.javaboy.vhr.employee.service.IPoliticsstatusService;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.RespPageBean;
import org.javaboy.vhr.framework.service.cache.CachedDictionary;
import org.javaboy.vhr.framework.service.cache.DictionaryCacheService;
import org.javaboy.vhr.system.service.IDepartmentService;
import org.javaboy.vhr.system.service.IJoblevelService;
import org.javaboy.vhr.system.service.IPositionService;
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

@RestController
@RequestMapping("/employee/basic")
public class EmployeeController {

    @Autowired
    IEmployeeService employeeService;

    @Autowired
    INationService nationService;

    @Autowired
    IPoliticsstatusService politicsstatusService;

    @Autowired
    IDepartmentService departmentService;

    @Autowired
    IJoblevelService joblevelService;

    @Autowired
    IPositionService positionService;

    @GetMapping
    public RespPageBean getEmployeeByPage(@RequestParam(defaultValue = "1") Integer page,
                                          @RequestParam(defaultValue = "10") Integer size,
                                          Employee employee) {
        return employeeService.getEmployeeByPage(page, size, employee);
    }

    @PostMapping("/emp")
    public RespBean addEmployee(@RequestBody Employee employee) {
        return employeeService.addEmployee(employee);
    }

    @PutMapping("/emp")
    public RespBean updateEmployee(@RequestBody Employee employee) {
        return employeeService.updateEmployee(employee);
    }

    @DeleteMapping("/emp/{id}")
    public RespBean deleteEmployeeById(@PathVariable Integer id) {
        return employeeService.deleteEmployeeById(id);
    }

    @GetMapping("/maxWorkID")
    public RespBean getMaxWorkID() {
        return RespBean.ok(null, employeeService.getMaxWorkID());
    }

    @GetMapping("/nations")
    @CachedDictionary(DictionaryCacheService.KEY_NATIONS)
    public RespBean getNations() {
        return RespBean.ok(null, nationService.list());
    }

    @GetMapping("/politicsstatus")
    @CachedDictionary(DictionaryCacheService.KEY_POLITICSSTATUS)
    public RespBean getPoliticsstatus() {
        return RespBean.ok(null, politicsstatusService.list());
    }

    @GetMapping("/departments")
    @CachedDictionary(DictionaryCacheService.KEY_DEPARTMENTS)
    public RespBean getDepartments() {
        return RespBean.ok(null, departmentService.list());
    }

    @GetMapping("/joblevels")
    @CachedDictionary(DictionaryCacheService.KEY_JOBLEVELS)
    public RespBean getJoblevels() {
        return RespBean.ok(null, joblevelService.list());
    }

    @GetMapping("/positions")
    @CachedDictionary(DictionaryCacheService.KEY_POSITIONS)
    public RespBean getPositions() {
        return RespBean.ok(null, positionService.list());
    }
}
