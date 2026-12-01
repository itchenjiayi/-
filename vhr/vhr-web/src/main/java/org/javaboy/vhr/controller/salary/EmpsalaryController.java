package org.javaboy.vhr.controller.salary;

import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.RespPageBean;
import org.javaboy.vhr.salary.service.IEmpsalaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/salary")
public class EmpsalaryController {

    @Autowired
    IEmpsalaryService empsalaryService;

    @GetMapping("/sobcfg")
    public RespPageBean getEmployeeSalaryByPage(@RequestParam(defaultValue = "1") Integer page,
                                                @RequestParam(defaultValue = "10") Integer size) {
        return empsalaryService.getEmployeeSalaryByPage(page, size);
    }

    @GetMapping("/table")
    public RespPageBean getSalaryTable(@RequestParam(defaultValue = "1") Integer page,
                                       @RequestParam(defaultValue = "10") Integer size) {
        return empsalaryService.getSalaryTable(page, size);
    }

    @PutMapping("/sobcfg")
    public RespBean updateEmployeeSalary(@RequestParam Integer eid, @RequestParam Integer sid) {
        return empsalaryService.updateEmployeeSalary(eid, sid);
    }
}
