package org.javaboy.vhr.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.javaboy.vhr.system.entity.AdjustSalary;

public interface AdjustSalaryMapper extends BaseMapper<AdjustSalary> {

    IPage<AdjustSalary> getAdjustSalaryByPage(Page<AdjustSalary> page,
                                              @Param("eid") Integer eid,
                                              @Param("name") String name);
}
