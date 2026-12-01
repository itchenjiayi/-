package org.javaboy.vhr.framework.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.Role;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 */
public interface IRoleService extends IService<Role> {

    /** 新增角色 */
    RespBean addRole(Role role);

    /** 更新角色 */
    RespBean updateRole(Role role);

    /** 查询某个角色已分配的菜单 id */
    List<Integer> getMenuIdsByRoleId(Integer rid);

    /** 覆盖式更新某个角色的菜单分配 */
    RespBean updateRoleMenus(Integer rid, List<Integer> mids);

    /** 删除角色：先清菜单关联，再删角色 */
    RespBean deleteRoleById(Integer rid);
}
