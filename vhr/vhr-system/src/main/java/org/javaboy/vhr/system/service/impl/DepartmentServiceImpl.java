package org.javaboy.vhr.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.javaboy.vhr.framework.annotation.Oplog;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.exception.BusinessException;
import org.javaboy.vhr.system.entity.Department;
import org.javaboy.vhr.system.mapper.DepartmentMapper;
import org.javaboy.vhr.system.service.IDepartmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 */
@Service
public class DepartmentServiceImpl extends ServiceImpl<DepartmentMapper, Department> implements IDepartmentService {

    @Override
    @Transactional
    @Oplog("新增部门")
    public RespBean addDepartment(Department department) {
        if (department.getEnabled() == null) {
            department.setEnabled(true);
        }
        if (department.getIsParent() == null) {
            department.setIsParent(false);
        }
        if (!save(department)) {
            throw new BusinessException("添加失败");
        }
        return RespBean.ok("添加成功");
    }

    @Override
    @Transactional
    @Oplog("更新部门")
    public RespBean updateDepartment(Department department) {
        if (!updateById(department)) {
            throw new BusinessException("更新失败");
        }
        return RespBean.ok("更新成功");
    }

    @Override
    @Transactional
    @Oplog("删除部门")
    public RespBean deleteDepartmentById(Integer id) {
        if (count(new QueryWrapper<Department>().eq("parent_id", id)) > 0) {
            throw new BusinessException("该部门下还有子部门，无法删除");
        }
        if (!removeById(id)) {
            throw new BusinessException("删除失败");
        }
        return RespBean.ok("删除成功");
    }
}
