package org.javaboy.vhr.controller.system;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.javaboy.vhr.framework.entity.Menu;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.Role;
import org.javaboy.vhr.framework.service.cache.CachedDictionary;
import org.javaboy.vhr.framework.service.cache.DictionaryCacheService;
import org.javaboy.vhr.framework.service.cache.EvictDictionary;
import org.javaboy.vhr.framework.service.IMenuService;
import org.javaboy.vhr.framework.service.IRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 权限组管理：角色 CRUD + 给角色分配菜单。
 * Controller 只负责收参、调 Service、返回；校验与写库在 Service 中完成。
 */
@RestController
@RequestMapping("/system/basic/role")
public class RoleController {

    @Autowired
    IRoleService roleService;

    @Autowired
    IMenuService menuService;

    /** 查询全部权限组 */
    @GetMapping
    @CachedDictionary(DictionaryCacheService.KEY_ROLES)
    public RespBean getAllRoles() {
        return RespBean.ok(null, roleService.list(new QueryWrapper<Role>().orderByAsc("id")));
    }

    /** 按 id 查询单个权限组 */
    @GetMapping("/{id}")
    public RespBean getRoleById(@PathVariable Integer id) {
        return RespBean.ok(null, roleService.getById(id));
    }

    /** 新增权限组 */
    @PostMapping
    @EvictDictionary(DictionaryCacheService.KEY_ROLES)
    public RespBean addRole(@RequestBody Role role) {
        return roleService.addRole(role);
    }

    /** 更新权限组 */
    @PutMapping
    @EvictDictionary(DictionaryCacheService.KEY_ROLES)
    public RespBean updateRole(@RequestBody Role role) {
        return roleService.updateRole(role);
    }

    /** 删除权限组：已分配给操作员时禁止删除 */
    @DeleteMapping("/{id}")
    @EvictDictionary(DictionaryCacheService.KEY_ROLES)
    public RespBean deleteRoleById(@PathVariable Integer id) {
        return roleService.deleteRoleById(id);
    }

    /**
     * 打开"分配权限"弹窗时调用：
     * 返回全部菜单 + 当前角色已选中的菜单 id。
     */
    @GetMapping("/{id}/menus")
    public RespBean getRoleMenus(@PathVariable Integer id) {
        List<Menu> menus = menuService.list(new QueryWrapper<Menu>().orderByAsc("id"));
        List<Integer> menuIds = roleService.getMenuIdsByRoleId(id);
        Map<String, Object> data = new HashMap<>();
        data.put("menus", menus);
        data.put("menuIds", menuIds);
        return RespBean.ok(null, data);
    }

    /** 保存某个角色的菜单分配 */
    @PutMapping("/{id}/menus")
    @EvictDictionary(DictionaryCacheService.KEY_ROLES)
    public RespBean updateRoleMenus(@PathVariable Integer id, @RequestBody List<Integer> mids) {
        return roleService.updateRoleMenus(id, mids);
    }
}
