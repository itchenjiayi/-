package org.javaboy.vhr.controller.system;

import org.javaboy.vhr.framework.entity.Hr;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.RespPageBean;
import org.javaboy.vhr.framework.service.IHrService;
import org.javaboy.vhr.framework.service.IRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 操作员管理：分页、增删改、角色分配。
 * 类前缀 /system/basic/hr 命中 menu.url 的 /system/basic/**，仅系统管理员可用。
 */
@RestController
@RequestMapping("/system/basic/hr")
public class HrController {

    @Autowired
    IHrService hrService;

    @Autowired
    IRoleService roleService;

    /** 分页查询操作员 */
    @GetMapping
    public RespPageBean getHrByPage(@RequestParam(defaultValue = "1") Integer page,
                                    @RequestParam(defaultValue = "10") Integer size,
                                    @RequestParam(required = false) String name) {
        return hrService.getHrByPage(page, size, name);
    }

    /** 下拉框用：查询全部权限组 */
    @GetMapping("/roles")
    public RespBean getAllRoles() {
        return RespBean.ok(null, roleService.list());
    }

    /** 查询某个操作员已分配的角色 id */
    @GetMapping("/{id}/roles")
    public RespBean getHrRoles(@PathVariable Integer id) {
        return RespBean.ok(null, hrService.getHrRoleIds(id));
    }

    /** 新增操作员 */
    @PostMapping
    public RespBean addHr(@RequestBody Hr hr) {
        return hrService.addHr(hr);
    }

    /** 更新操作员 */
    @PutMapping
    public RespBean updateHr(@RequestBody Hr hr) {
        return hrService.updateHr(hr);
    }

    /** 删除操作员 */
    @DeleteMapping("/{id}")
    public RespBean deleteHr(@PathVariable Integer id) {
        return hrService.deleteHr(id);
    }

    /** 保存某个操作员的角色分配 */
    @PutMapping("/{id}/roles")
    public RespBean updateHrRoles(@PathVariable Integer id, @RequestBody List<Integer> rids) {
        return hrService.updateHrRoles(id, rids);
    }
}
