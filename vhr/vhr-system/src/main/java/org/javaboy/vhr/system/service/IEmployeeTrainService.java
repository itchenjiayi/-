package org.javaboy.vhr.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.RespPageBean;
import org.javaboy.vhr.system.entity.EmployeeTrain;

public interface IEmployeeTrainService extends IService<EmployeeTrain> {

    RespPageBean getEmployeeTrainByPage(Integer page, Integer size, Integer eid, String name);

    RespBean addEmployeeTrain(EmployeeTrain employeeTrain);

    RespBean updateEmployeeTrain(EmployeeTrain employeeTrain);

    RespBean deleteEmployeeTrainById(Integer id);
}
