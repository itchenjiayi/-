package org.javaboy.vhr.framework.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.javaboy.vhr.framework.annotation.Oplog;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.Role;
import org.javaboy.vhr.framework.exception.BusinessException;
import org.javaboy.vhr.framework.mapper.HrMapper;
import org.javaboy.vhr.framework.mapper.MenuRoleMapper;
import org.javaboy.vhr.framework.mapper.RoleMapper;
import org.javaboy.vhr.framework.service.IRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 */
@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements IRoleService {

    @Autowired
    MenuRoleMapper menuRoleMapper;

    @Autowired
    HrMapper hrMapper;

    @Override
    @Transactional
    @Oplog("新增权限组")
    public RespBean addRole(Role role) {
        if (role.getName() == null || role.getName().trim().isEmpty()) {
            throw new BusinessException("权限组英文名不能为空");
        }
        if (role.getNameZh() == null || role.getNameZh().trim().isEmpty()) {
            throw new BusinessException("权限组中文名不能为空");
        }
        if (count(new QueryWrapper<Role>().eq("name", role.getName())) > 0) {
            throw new BusinessException("权限组英文名重复，添加失败");
        }
        if (!save(role)) {
            throw new BusinessException("添加失败");
        }
        return RespBean.ok("添加成功", role);
    }

    @Override
    @Transactional
    @Oplog("更新权限组")
    public RespBean updateRole(Role role) {
        if (role.getId() == null) {
            throw new BusinessException("权限组 id 不能为空");
        }
        if (role.getName() != null && !role.getName().trim().isEmpty()
                && count(new QueryWrapper<Role>()
                        .eq("name", role.getName())
                        .ne("id", role.getId())) > 0) {
            throw new BusinessException("权限组英文名重复，更新失败");
        }
        if (!updateById(role)) {
            throw new BusinessException("更新失败");
        }
        return RespBean.ok("更新成功");
    }

    @Override
    public List<Integer> getMenuIdsByRoleId(Integer rid) {
        return menuRoleMapper.getMenuIdsByRoleId(rid);
    }

    /**
     * 覆盖式更新：先删掉旧分配，再按新列表逐条插入。
     * 加事务保证"删完插入失败"时能回滚，不会把角色菜单清空。
     */
    @Override
    @Transactional
    @Oplog("分配权限组菜单")
    public RespBean updateRoleMenus(Integer rid, List<Integer> mids) {
        if (getById(rid) == null) {
            throw new BusinessException("权限组不存在");
        }
        menuRoleMapper.deleteByRoleId(rid);
        if (mids != null) {
            for (Integer mid : mids) {
                menuRoleMapper.insertMenuRole(mid, rid);
            }
        }
        return RespBean.ok("权限分配成功");
    }

    /**
     * 删除权限组。
     *
     * <p>失败分支一律 {@code throw new BusinessException(...)} 而不是 return error：
     * <ul>
     *   <li>BusinessException 是非受检异常，抛出后会触发事务自动回滚，
     *       不需要再手动 {@code setRollbackOnly()}；</li>
     *   <li>异常冒到最外层由 {@code GlobalExceptionHandler} 统一转成 RespBean。</li>
     * </ul>
     */
    @Override
    @Transactional
    @Oplog("删除权限组")
    public RespBean deleteRoleById(Integer rid) {
        Role role = getById(rid);
        if (role == null) {
            throw new BusinessException("权限组不存在，删除失败");
        }
        // 已分配给操作员的角色不能删，否则 hr_role 外键会拦截
        if (hrMapper.countHrRoleByRoleId(rid) > 0) {
            throw new BusinessException("该权限组已分配给操作员，无法删除");
        }
        // 先清 menu_role，再删 role；role 删除失败时抛异常，事务自动回滚已清的关联
        menuRoleMapper.deleteByRoleId(rid);
        if (!removeById(rid)) {
            throw new BusinessException("删除失败");
        }
        return RespBean.ok("删除成功");
    }
}
