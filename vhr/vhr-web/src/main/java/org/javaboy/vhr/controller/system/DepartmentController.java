package org.javaboy.vhr.controller.system;

import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.service.cache.DictionaryCacheService;
import org.javaboy.vhr.framework.service.cache.EvictDictionary;
import org.javaboy.vhr.system.entity.Department;
import org.javaboy.vhr.system.service.IDepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 部门管理：基础 CRUD。
 * 类前缀 /system/basic/dep + 方法注解 = 最终接口地址。
 * Controller 只负责收参、调 Service、返回；校验与写库在 Service 中完成。
 */
@RestController
@RequestMapping("/system/basic/dep")
public class DepartmentController {

    @Autowired
    IDepartmentService departmentService;

    /** 查询全部部门（前端据此构建部门树） */
    @GetMapping
    public RespBean getDepartments() {
        return RespBean.ok(null, departmentService.list());
    }

    /** 按 id 查询单个部门 */
    @GetMapping("/{id}")
    public RespBean getDepartmentById(@PathVariable Integer id) {
        return RespBean.ok(null, departmentService.getById(id));
    }

    /** 新增部门：未指定启用状态/父级标记时补默认值 */
    @PostMapping
    @EvictDictionary(DictionaryCacheService.KEY_DEPARTMENTS)
    public RespBean addDepartment(@RequestBody Department department) {
        return departmentService.addDepartment(department);
    }

    /** 更新部门：按主键 id 更新 */
    @PutMapping
    @EvictDictionary(DictionaryCacheService.KEY_DEPARTMENTS)
    public RespBean updateDepartment(@RequestBody Department department) {
        return departmentService.updateDepartment(department);
    }

    /** 删除部门：有子部门时禁止删除，避免出现孤儿部门 */
    @DeleteMapping("/{id}")
    @EvictDictionary(DictionaryCacheService.KEY_DEPARTMENTS)
    public RespBean deleteDepartmentById(@PathVariable Integer id) {
        return departmentService.deleteDepartmentById(id);
    }
}
