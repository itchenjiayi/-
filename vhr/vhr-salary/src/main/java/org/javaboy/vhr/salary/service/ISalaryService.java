package org.javaboy.vhr.salary.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.RespPageBean;
import org.javaboy.vhr.salary.entity.Salary;

public interface ISalaryService extends IService<Salary> {

    RespPageBean getSalaryByPage(Integer page, Integer size);

    RespBean addSalary(Salary salary);

    RespBean updateSalary(Salary salary);

    RespBean deleteSalaryById(Integer id);
}
