package org.javaboy.vhr.employee.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.javaboy.vhr.employee.entity.Employee;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.RespPageBean;

public interface IEmployeeService extends IService<Employee> {

    RespPageBean getEmployeeByPage(Integer page, Integer size, Employee employee);

    RespBean addEmployee(Employee employee);

    RespBean updateEmployee(Employee employee);

    RespBean deleteEmployeeById(Integer id);

    Integer getMaxWorkID();
}
