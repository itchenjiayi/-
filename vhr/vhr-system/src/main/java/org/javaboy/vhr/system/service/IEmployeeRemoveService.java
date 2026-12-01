package org.javaboy.vhr.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.RespPageBean;
import org.javaboy.vhr.system.entity.EmployeeRemove;

public interface IEmployeeRemoveService extends IService<EmployeeRemove> {

    RespPageBean getEmployeeRemoveByPage(Integer page, Integer size, Integer eid, String name);

    RespBean addEmployeeRemove(EmployeeRemove employeeRemove);

    RespBean updateEmployeeRemove(EmployeeRemove employeeRemove);

    RespBean deleteEmployeeRemoveById(Integer id);
}
