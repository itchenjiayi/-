package org.javaboy.vhr.controller.system;

import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.service.cache.DictionaryCacheService;
import org.javaboy.vhr.framework.service.cache.EvictDictionary;
import org.javaboy.vhr.framework.entity.RespPageBean;
import org.javaboy.vhr.system.entity.Position;
import org.javaboy.vhr.system.service.IPositionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
/*
* 它 = @Controller + @ResponseBody。
- @Controller：告诉 Spring“这是一个处理请求的类”，启动时扫描成 Bean
- @ResponseBody：告诉 Spring“这个类里方法的返回值，直接写进响应体”，不要去找页面
所以它不是捕获请求，而是“登记这个类为控制器 + 规定返回值的处理方式”
* */
@RequestMapping("/system/basic/position")
/*
这是路径前缀，不是完整地址。
它相当于给这个类所有方法加了个公共前缀：
类前缀  /system/basic/position
方法路径 /{id}
最终地址 /system/basic/position/{id}
*/
public class PositionController {

    @Autowired
    IPositionService positionService;

    @GetMapping("/{id}")
    //@PathVariable取路劲里的数如/position/5 的 5
    public RespBean getPositionById(@PathVariable Integer id) {
        return RespBean.ok(null, positionService.getById(id));
    }
    @GetMapping
    // @RequestParam 取问号后的参数
    // defaultValue 表示不传就用默认值（page=1、size=10），所以 GET /position 也能用
    public RespPageBean getPositionsByPage(@RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        return positionService.getPositionsByPage(page, size);
    }

    @PutMapping
    @EvictDictionary(DictionaryCacheService.KEY_POSITIONS)
    //@RequestBody取请求体里的参数
    public RespBean updatePositionById(@RequestBody Position position) {
        return positionService.updatePosition(position);
    }

    @PostMapping
    @EvictDictionary(DictionaryCacheService.KEY_POSITIONS)
    public RespBean addPosition(@RequestBody Position position) {
        return positionService.addPosition(position);
    }

    @DeleteMapping("/{id}")
    @EvictDictionary(DictionaryCacheService.KEY_POSITIONS)
    public RespBean deletePositionById(@PathVariable Integer id) {
        return positionService.deletePositionById(id);
    }
}
