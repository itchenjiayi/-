package org.javaboy.vhr.salary.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.RespPageBean;
import org.javaboy.vhr.salary.entity.Empsalary;

import java.util.Map;

public interface IEmpsalaryService extends IService<Empsalary> {

    RespPageBean getEmployeeSalaryByPage(Integer page, Integer size);

    RespPageBean getSalaryTable(Integer page, Integer size);

    RespPageBean getSalarySearch(Integer page, Integer size, String name, Integer departmentId);

    Map<String, Object> getMonthSummary();

    RespBean updateEmployeeSalary(Integer eid, Integer sid);
}
