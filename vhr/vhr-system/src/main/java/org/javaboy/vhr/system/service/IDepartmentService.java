package org.javaboy.vhr.system.service;

import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.system.entity.Department;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 */
public interface IDepartmentService extends IService<Department> {

    RespBean addDepartment(Department department);

    RespBean updateDepartment(Department department);

    RespBean deleteDepartmentById(Integer id);
}
