package org.javaboy.vhr.salary.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.javaboy.vhr.framework.annotation.Oplog;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.RespPageBean;
import org.javaboy.vhr.framework.exception.BusinessException;
import org.javaboy.vhr.salary.entity.Salary;
import org.javaboy.vhr.salary.mapper.SalaryMapper;
import org.javaboy.vhr.salary.service.ISalaryService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SalaryServiceImpl extends ServiceImpl<SalaryMapper, Salary> implements ISalaryService {

    @Override
    public RespPageBean getSalaryByPage(Integer page, Integer size) {
        IPage<Salary> result = page(new Page<>(page, size));
        List<Salary> records = result.getRecords();
        long total = result.getTotal();
        return new RespPageBean(total, records);
    }

    @Override
    @Oplog("新增薪资账套")
    public RespBean addSalary(Salary salary) {
        QueryWrapper<Salary> qw = new QueryWrapper<>();
        qw.lambda().eq(Salary::getName, salary.getName());
        Salary one = getOne(qw);
        if (one == null) {
            if (salary.getCreateDate() == null) {
                salary.setCreateDate(LocalDateTime.now());
            }
            if (!save(salary)) {
                throw new BusinessException("添加失败");
            }
            return RespBean.ok("添加成功");
        } else {
            throw new BusinessException("账套名称重复，添加失败");
        }
    }

    @Override
    @Oplog("更新薪资账套")
    public RespBean updateSalary(Salary salary) {
        if (!updateById(salary)) {
            throw new BusinessException("更新失败");
        }
        return RespBean.ok("更新成功");
    }

    @Override
    @Oplog("删除薪资账套")
    public RespBean deleteSalaryById(Integer id) {
        Salary one = getById(id);
        if (one == null) {
            throw new BusinessException("数据不存在，删除失败");
        }
        if (!removeById(id)) {
            throw new BusinessException("删除失败");
        }
        return RespBean.ok("删除成功");
    }
}
