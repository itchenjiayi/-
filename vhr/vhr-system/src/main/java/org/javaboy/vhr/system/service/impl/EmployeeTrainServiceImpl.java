package org.javaboy.vhr.system.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.javaboy.vhr.framework.annotation.Oplog;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.RespPageBean;
import org.javaboy.vhr.framework.exception.BusinessException;
import org.javaboy.vhr.system.entity.EmployeeTrain;
import org.javaboy.vhr.system.mapper.EmployeeTrainMapper;
import org.javaboy.vhr.system.service.IEmployeeTrainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class EmployeeTrainServiceImpl extends ServiceImpl<EmployeeTrainMapper, EmployeeTrain> implements IEmployeeTrainService {

    @Autowired
    EmployeeTrainMapper employeeTrainMapper;

    @Override
    public RespPageBean getEmployeeTrainByPage(Integer page, Integer size, Integer eid, String name) {
        Page<EmployeeTrain> p = new Page<>(page, size);
        IPage<EmployeeTrain> iPage = employeeTrainMapper.getEmployeeTrainByPage(p, eid, name);
        return new RespPageBean(iPage.getTotal(), iPage.getRecords());
    }

    @Override
    @Transactional
    @Oplog("新增培训记录")
    public RespBean addEmployeeTrain(EmployeeTrain employeeTrain) {
        if (employeeTrain.getEid() == null) {
            throw new BusinessException("请选择员工");
        }
        if (employeeTrain.getTrainContent() == null || employeeTrain.getTrainContent().trim().isEmpty()) {
            throw new BusinessException("培训内容不能为空");
        }
        if (employeeTrain.getTrainDate() == null) {
            employeeTrain.setTrainDate(LocalDate.now());
        }
        if (!save(employeeTrain)) {
            throw new BusinessException("添加失败");
        }
        return RespBean.ok("添加成功");
    }

    @Override
    @Transactional
    @Oplog("更新培训记录")
    public RespBean updateEmployeeTrain(EmployeeTrain employeeTrain) {
        if (employeeTrain.getId() == null) {
            throw new BusinessException("培训记录 id 不能为空");
        }
        if (!updateById(employeeTrain)) {
            throw new BusinessException("更新失败");
        }
        return RespBean.ok("更新成功");
    }

    @Override
    @Transactional
    @Oplog("删除培训记录")
    public RespBean deleteEmployeeTrainById(Integer id) {
        if (getById(id) == null) {
            throw new BusinessException("数据不存在，删除失败");
        }
        if (!removeById(id)) {
            throw new BusinessException("删除失败");
        }
        return RespBean.ok("删除成功");
    }
}
