package org.javaboy.vhr.system.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.javaboy.vhr.framework.annotation.Oplog;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.exception.BusinessException;
import org.javaboy.vhr.system.entity.Employeeec;
import org.javaboy.vhr.system.mapper.EmployeeecMapper;
import org.javaboy.vhr.system.service.IEmployeeecService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 */
@Service
public class EmployeeecServiceImpl extends ServiceImpl<EmployeeecMapper, Employeeec> implements IEmployeeecService {

    @Override
    public IPage<Employeeec> getEmployeeecByPage(Integer page, Integer size, Integer eid, String name) {
        return baseMapper.getEmployeeecByPage(new Page<>(page, size), eid, name);
    }

    @Override
    @Transactional
    @Oplog("新增员工奖惩记录")
    public RespBean addEmployeeec(Employeeec employeeec) {
        if (employeeec.getEid() == null) {
            throw new BusinessException("请选择员工");
        }
        if (employeeec.getEcReason() == null || employeeec.getEcReason().trim().isEmpty()) {
            throw new BusinessException("奖惩原因不能为空");
        }
        if (employeeec.getEcDate() == null) {
            employeeec.setEcDate(LocalDate.now());
        }
        if (employeeec.getEcType() == null) {
            employeeec.setEcType(0);
        }
        if (!save(employeeec)) {
            throw new BusinessException("添加失败");
        }
        return RespBean.ok("添加成功");
    }

    @Override
    @Transactional
    @Oplog("更新员工奖惩记录")
    public RespBean updateEmployeeec(Employeeec employeeec) {
        if (employeeec.getId() == null) {
            throw new BusinessException("奖惩记录 id 不能为空");
        }
        if (!updateById(employeeec)) {
            throw new BusinessException("更新失败");
        }
        return RespBean.ok("更新成功");
    }

    @Override
    @Transactional
    @Oplog("删除员工奖惩记录")
    public RespBean deleteEmployeeecById(Integer id) {
        if (getById(id) == null) {
            throw new BusinessException("数据不存在，删除失败");
        }
        if (!removeById(id)) {
            throw new BusinessException("删除失败");
        }
        return RespBean.ok("删除成功");
    }
}
