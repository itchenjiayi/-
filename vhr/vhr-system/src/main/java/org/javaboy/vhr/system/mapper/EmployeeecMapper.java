package org.javaboy.vhr.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.javaboy.vhr.system.entity.Employeeec;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 */
public interface EmployeeecMapper extends BaseMapper<Employeeec> {

    /**
     * 分页查询员工奖惩，联表带出员工姓名和工号。
     * Page 放在第一个参数，分页插件会自动追加 COUNT 和 LIMIT。
     */
    IPage<Employeeec> getEmployeeecByPage(Page<Employeeec> page,
                                          @Param("eid") Integer eid,
                                          @Param("name") String name);
}
