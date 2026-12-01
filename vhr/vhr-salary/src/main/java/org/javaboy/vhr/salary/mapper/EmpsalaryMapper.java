package org.javaboy.vhr.salary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.javaboy.vhr.salary.entity.Empsalary;

import java.util.Map;

public interface EmpsalaryMapper extends BaseMapper<Empsalary> {

    IPage<Empsalary> getEmployeeSalaryByPage(Page<Empsalary> page);

    IPage<Empsalary> getSalaryTable(Page<Empsalary> page);

    IPage<Empsalary> getSalarySearch(Page<Empsalary> page,
                                     @Param("name") String name,
                                     @Param("departmentId") Integer departmentId);

    Map<String, Object> getMonthSummary();
}
