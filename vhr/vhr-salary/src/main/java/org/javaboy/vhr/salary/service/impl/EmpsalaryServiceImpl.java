package org.javaboy.vhr.salary.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.javaboy.vhr.framework.annotation.Oplog;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.RespPageBean;
import org.javaboy.vhr.framework.exception.BusinessException;
import org.javaboy.vhr.salary.entity.Empsalary;
import org.javaboy.vhr.salary.mapper.EmpsalaryMapper;
import org.javaboy.vhr.salary.service.IEmpsalaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class EmpsalaryServiceImpl extends ServiceImpl<EmpsalaryMapper, Empsalary> implements IEmpsalaryService {

    @Autowired
    EmpsalaryMapper empsalaryMapper;

    @Override
    public RespPageBean getEmployeeSalaryByPage(Integer page, Integer size) {
        Page<Empsalary> p = new Page<>(page, size);
        IPage<Empsalary> iPage = empsalaryMapper.getEmployeeSalaryByPage(p);
        List<Empsalary> records = iPage.getRecords();
        long total = iPage.getTotal();
        return new RespPageBean(total, records);
    }

    /**
     * 工资表分页：LEFT JOIN empsalary/salary，没配置账套的员工也显示（工资字段为 null）。
     */
    @Override
    public RespPageBean getSalaryTable(Integer page, Integer size) {
        Page<Empsalary> p = new Page<>(page, size);
        IPage<Empsalary> iPage = empsalaryMapper.getSalaryTable(p);
        List<Empsalary> records = iPage.getRecords();
        long total = iPage.getTotal();
        return new RespPageBean(total, records);
    }

    /**
     * 工资表查询：支持按姓名/工号、部门筛选。
     */
    @Override
    public RespPageBean getSalarySearch(Integer page, Integer size, String name, Integer departmentId) {
        Page<Empsalary> p = new Page<>(page, size);
        IPage<Empsalary> iPage = empsalaryMapper.getSalarySearch(p, name, departmentId);
        List<Empsalary> records = iPage.getRecords();
        long total = iPage.getTotal();
        return new RespPageBean(total, records);
    }

    /**
     * 月末处理：汇总当前工资账套的应发、扣款与实发金额。
     */
    @Override
    public Map<String, Object> getMonthSummary() {
        return empsalaryMapper.getMonthSummary();
    }

    @Override
    @Oplog("设置员工薪资")
    public RespBean updateEmployeeSalary(Integer eid, Integer sid) {
        QueryWrapper<Empsalary> qw = new QueryWrapper<>();
        qw.eq("eid", eid);
        Empsalary empsalary = getOne(qw);
        if (empsalary == null) {
            empsalary = new Empsalary();
            empsalary.setEid(eid);
            empsalary.setSid(sid);
            if (!save(empsalary)) {
                throw new BusinessException("设置失败");
            }
            return RespBean.ok("设置成功");
        } else {
            empsalary.setSid(sid);
            if (!updateById(empsalary)) {
                throw new BusinessException("更新失败");
            }
            return RespBean.ok("更新成功");
        }
    }
}
