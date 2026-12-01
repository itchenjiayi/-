package org.javaboy.vhr.employee.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.javaboy.vhr.employee.entity.Employee;
import org.javaboy.vhr.employee.mapper.EmployeeMapper;
import org.javaboy.vhr.salary.mapper.EmpsalaryMapper;
import org.javaboy.vhr.employee.service.IEmployeeService;
import org.javaboy.vhr.framework.annotation.Oplog;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.RespPageBean;
import org.javaboy.vhr.framework.exception.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.DecimalFormat;
import java.util.List;

@Service
public class EmployeeServiceImpl extends ServiceImpl<EmployeeMapper, Employee> implements IEmployeeService {

    @Autowired
    EmployeeMapper employeeMapper;

    @Autowired
    EmpsalaryMapper empsalaryMapper;

    private static final DecimalFormat decimalFormat = new DecimalFormat("000000");

    /**
     * 分页查询员工（带部门/职称/职位/民族/政治面貌名称）。
     * 注意：XML 里不要手写 LIMIT，分页插件会根据 Page 参数自动执行 COUNT + LIMIT。
     */
    @Override
    public RespPageBean getEmployeeByPage(Integer page, Integer size, Employee employee) {
        // 分页参数：第 page 页、每页 size 条
        Page<Employee> p = new Page<>(page, size);
        // 执行自定义联查 SQL；插件把 COUNT 结果和当前页数据回填进 p，再返回给 iPage
        IPage<Employee> iPage = employeeMapper.getEmployeeByPage(p, employee);
        /*-- 第 1 条：算总数（total 来源）
        SELECT COUNT(*) FROM employee e LEFT JOIN ... WHERE ...
        -- 第 2 条：取当前页（records 来源）
        SELECT ... FROM employee e LEFT JOIN ... WHERE ...
        LIMIT 10 OFFSET 10;   -- 插件根据 page=2,size=10 自动补的*/
        // 当前页的数据列表（表格里要显示的那些行）
        List<Employee> records = iPage.getRecords();
        // 符合条件的总条数（跨所有页，不是本页条数），前端用 total / size 算总页数
        long total = iPage.getTotal();
        // 打包成 { total, data } 返回给前端
        return new RespPageBean(total, records);
    }

    /**
     * 新增员工：补工号 -> 查重(工号/身份证) -> 补默认在职状态 -> 保存。
     */
    @Override
    @Oplog("新增员工")
    public RespBean addEmployee(Employee employee) {
        // 1. 工号为空时自动生成：取当前最大工号 +1，用 DecimalFormat 补成 6 位
        if (employee.getWorkId() == null || employee.getWorkId().equals("")) {
            Integer maxWorkID = getMaxWorkID();
            // 表空时 max(workId) 返回 null，兜底为 0，避免 +1 出现 NPE
            if (maxWorkID == null) {
                maxWorkID = 0;
            }
            // 注意顺序：先 +1 再 format；反过来 format 完再 parseInt 会把补零吃掉
            employee.setWorkId(decimalFormat.format(maxWorkID + 1));
        }

        // 2. 工号查重：QueryWrapper 里的列名是数据库列名（下划线），不是 Java 属性名
        QueryWrapper<Employee> qw = new QueryWrapper<>();
        qw.eq("work_id", employee.getWorkId());
        if (getOne(qw) != null) {
            throw new BusinessException("工号已存在，添加失败");
        }

        // 3. 身份证查重：只有填了才查，空值不参与
        if (employee.getIdCard() != null && !employee.getIdCard().equals("")) {
            QueryWrapper<Employee> qw2 = new QueryWrapper<>();
            qw2.eq("id_card", employee.getIdCard());
            if (getOne(qw2) != null) {
                throw new BusinessException("身份证号已存在，添加失败");
            }
        }

        // 4. 未指定在职状态时默认「在职」
        if (employee.getWorkState() == null) {
            employee.setWorkState("在职");
        }

        // 5. 保存：失败时抛业务异常，由事务/全局处理器统一处理
        if (!save(employee)) {
            throw new BusinessException("添加失败");
        }
        return RespBean.ok("添加成功");
    }

    /**
     * 按主键 id 更新。
     * 注意：MyBatis-Plus 默认只更新非 null 字段，null 字段不会被清空。
     */
    @Override
    @Oplog("更新员工")
    public RespBean updateEmployee(Employee employee) {
        if (!updateById(employee)) {
            throw new BusinessException("更新失败");
        }
        return RespBean.ok("更新成功");
    }

    /**
     * 删除员工：先校验存在 -> 删子表 empsalary -> 删主表 employee。
     * 加 @Transactional：两条删除要么都成功，要么都回滚，避免子表删了、主表还在。
     */
    @Override
    @Transactional
    @Oplog("删除员工")
    public RespBean deleteEmployeeById(Integer id) {
        // 1. 数据不存在直接返回失败
        Employee one = getById(id);
        if (one == null) {
            throw new BusinessException("数据不存在，删除失败");
        }
        // 2. 先删子表 empsalary（eid = 员工 id），避免外键冲突
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<org.javaboy.vhr.salary.entity.Empsalary> qw = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        qw.eq("eid", id);
        empsalaryMapper.delete(qw);
        // 3. 再删主表员工；失败时抛非受检异常，事务自动回滚已删的子表
        if (!removeById(id)) {
            throw new BusinessException("删除失败");
        }
        return RespBean.ok("删除成功");
    }

    /**
     * 查询当前最大工号（XML: select max(workId) from employee）。
     * workId 定长补零，所以字符串 max 等价于数值 max；表空时返回 null。
     */
    @Override
    public Integer getMaxWorkID() {
        return employeeMapper.getMaxWorkID();
    }
}
