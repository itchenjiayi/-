package org.javaboy.vhr.system.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.javaboy.vhr.framework.annotation.Oplog;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.RespPageBean;
import org.javaboy.vhr.framework.exception.BusinessException;
import org.javaboy.vhr.system.entity.AdjustSalary;
import org.javaboy.vhr.system.mapper.AdjustSalaryMapper;
import org.javaboy.vhr.system.service.IAdjustSalaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class AdjustSalaryServiceImpl extends ServiceImpl<AdjustSalaryMapper, AdjustSalary> implements IAdjustSalaryService {

    @Autowired
    AdjustSalaryMapper adjustSalaryMapper;

    @Override
    public RespPageBean getAdjustSalaryByPage(Integer page, Integer size, Integer eid, String name) {
        Page<AdjustSalary> p = new Page<>(page, size);
        IPage<AdjustSalary> iPage = adjustSalaryMapper.getAdjustSalaryByPage(p, eid, name);
        return new RespPageBean(iPage.getTotal(), iPage.getRecords());
    }

    @Override
    @Transactional
    @Oplog("新增调薪记录")
    public RespBean addAdjustSalary(AdjustSalary adjustSalary) {
        if (adjustSalary.getEid() == null) {
            throw new BusinessException("请选择员工");
        }
        if (adjustSalary.getAfterSalary() == null) {
            throw new BusinessException("调后薪资不能为空");
        }
        if (adjustSalary.getAsDate() == null) {
            adjustSalary.setAsDate(LocalDate.now());
        }
        if (!save(adjustSalary)) {
            throw new BusinessException("添加失败");
        }
        return RespBean.ok("添加成功");
    }

    @Override
    @Transactional
    @Oplog("更新调薪记录")
    public RespBean updateAdjustSalary(AdjustSalary adjustSalary) {
        if (adjustSalary.getId() == null) {
            throw new BusinessException("调薪记录 id 不能为空");
        }
        if (!updateById(adjustSalary)) {
            throw new BusinessException("更新失败");
        }
        return RespBean.ok("更新成功");
    }

    @Override
    @Transactional
    @Oplog("删除调薪记录")
    public RespBean deleteAdjustSalaryById(Integer id) {
        if (getById(id) == null) {
            throw new BusinessException("数据不存在，删除失败");
        }
        if (!removeById(id)) {
            throw new BusinessException("删除失败");
        }
        return RespBean.ok("删除成功");
    }
}
