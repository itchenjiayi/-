package org.javaboy.vhr.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.javaboy.vhr.system.entity.EmployeeTrain;

public interface EmployeeTrainMapper extends BaseMapper<EmployeeTrain> {

    /**
     * 分页查询培训记录，联表带出员工姓名和工号。
     * Page 放在第一个参数，分页插件会自动追加 COUNT 和 LIMIT。
     */
    IPage<EmployeeTrain> getEmployeeTrainByPage(Page<EmployeeTrain> page,
                                                @Param("eid") Integer eid,
                                                @Param("name") String name);
}
