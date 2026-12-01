package org.javaboy.vhr.controller.system;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.service.cache.DictionaryCacheService;
import org.javaboy.vhr.framework.service.cache.EvictDictionary;
import org.javaboy.vhr.system.entity.Joblevel;
import org.javaboy.vhr.system.service.IJoblevelService;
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
 * 职称管理：基础 CRUD。
 * 类前缀 /system/basic/joblevel + 方法注解 = 最终接口地址。
 * Controller 只负责收参、调 Service、返回；校验与写库在 Service 中完成。
 */
@RestController
@RequestMapping("/system/basic/joblevel")
public class JoblevelController {

    @Autowired
    IJoblevelService joblevelService;

    /** 查询全部职称（职称数据量小，前端直接列表展示） */
    @GetMapping
    public RespBean getAllJoblevels() {
        return RespBean.ok(null, joblevelService.list(new QueryWrapper<Joblevel>().orderByAsc("id")));
    }

    /** 按 id 查询单个职称 */
    @GetMapping("/{id}")
    public RespBean getJoblevelById(@PathVariable Integer id) {
        return RespBean.ok(null, joblevelService.getById(id));
    }

    /** 新增职称：校重名 + 补默认值 */
    @PostMapping
    @EvictDictionary(DictionaryCacheService.KEY_JOBLEVELS)
    public RespBean addJoblevel(@RequestBody Joblevel joblevel) {
        return joblevelService.addJoblevel(joblevel);
    }

    /** 更新职称：按主键 id 更新，重名时拒绝 */
    @PutMapping
    @EvictDictionary(DictionaryCacheService.KEY_JOBLEVELS)
    public RespBean updateJoblevel(@RequestBody Joblevel joblevel) {
        return joblevelService.updateJoblevel(joblevel);
    }

    /** 删除职称：先确认存在 */
    @DeleteMapping("/{id}")
    @EvictDictionary(DictionaryCacheService.KEY_JOBLEVELS)
    public RespBean deleteJoblevelById(@PathVariable Integer id) {
        return joblevelService.deleteJoblevelById(id);
    }
}
