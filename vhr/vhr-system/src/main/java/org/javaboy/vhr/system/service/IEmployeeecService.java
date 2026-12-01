package org.javaboy.vhr.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.system.entity.Employeeec;

/**
 * <p>
 *  服务类
 * </p>
 *
 */
public interface IEmployeeecService extends IService<Employeeec> {

    /**
     * 分页查询员工奖惩。
     *
     * @param page 页码
     * @param size 每页条数
     * @param eid  员工 id 筛选（可选）
     * @param name 员工姓名/工号筛选（可选）
     */
    IPage<Employeeec> getEmployeeecByPage(Integer page, Integer size, Integer eid, String name);

    RespBean addEmployeeec(Employeeec employeeec);

    RespBean updateEmployeeec(Employeeec employeeec);

    RespBean deleteEmployeeecById(Integer id);
}
