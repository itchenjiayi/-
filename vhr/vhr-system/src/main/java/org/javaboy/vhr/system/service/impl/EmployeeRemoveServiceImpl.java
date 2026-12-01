package org.javaboy.vhr.system.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.javaboy.vhr.framework.annotation.Oplog;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.RespPageBean;
import org.javaboy.vhr.framework.exception.BusinessException;
import org.javaboy.vhr.system.entity.EmployeeRemove;
import org.javaboy.vhr.system.mapper.EmployeeRemoveMapper;
import org.javaboy.vhr.system.service.IEmployeeRemoveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class EmployeeRemoveServiceImpl extends ServiceImpl<EmployeeRemoveMapper, EmployeeRemove> implements IEmployeeRemoveService {

    @Autowired
    EmployeeRemoveMapper employeeRemoveMapper;

    @Override
    public RespPageBean getEmployeeRemoveByPage(Integer page, Integer size, Integer eid, String name) {
        Page<EmployeeRemove> p = new Page<>(page, size);
        IPage<EmployeeRemove> iPage = employeeRemoveMapper.getEmployeeRemoveByPage(p, eid, name);
        return new RespPageBean(iPage.getTotal(), iPage.getRecords());
    }

    @Override
    @Transactional
    @Oplog("新增员工调动记录")
    public RespBean addEmployeeRemove(EmployeeRemove employeeRemove) {
        if (employeeRemove.getEid() == null) {
            throw new BusinessException("请选择员工");
        }
        if (employeeRemove.getAfterDepId() == null) {
            throw new BusinessException("请选择调动后部门");
        }
        if (employeeRemove.getAfterJobId() == null) {
            throw new BusinessException("请选择调动后职称");
        }
        if (employeeRemove.getRemoveDate() == null) {
            employeeRemove.setRemoveDate(LocalDate.now());
        }
        if (!save(employeeRemove)) {
            throw new BusinessException("添加失败");
        }
        return RespBean.ok("添加成功");
    }

    @Override
    @Transactional
    @Oplog("更新员工调动记录")
    public RespBean updateEmployeeRemove(EmployeeRemove employeeRemove) {
        if (employeeRemove.getId() == null) {
            throw new BusinessException("调动记录 id 不能为空");
        }
        if (!updateById(employeeRemove)) {
            throw new BusinessException("更新失败");
        }
        return RespBean.ok("更新成功");
    }

    @Override
    @Transactional
    @Oplog("删除员工调动记录")
    public RespBean deleteEmployeeRemoveById(Integer id) {
        if (getById(id) == null) {
            throw new BusinessException("数据不存在，删除失败");
        }
        if (!removeById(id)) {
            throw new BusinessException("删除失败");
        }
        return RespBean.ok("删除成功");
    }
}
