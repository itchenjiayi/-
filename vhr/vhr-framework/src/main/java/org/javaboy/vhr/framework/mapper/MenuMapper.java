package org.javaboy.vhr.framework.mapper;

import org.javaboy.vhr.framework.entity.Menu;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.javaboy.vhr.framework.entity.vo.MenuVO;
import org.javaboy.vhr.framework.entity.vo.MenuWithRole;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 */
//该接口提供了两种对数据库操作的接口，一个是查询数据库然后返回该角色可以观看的网址，一个是返回所有菜单以及对应的角色权限
public interface MenuMapper extends BaseMapper<Menu> {

    List<MenuVO> getMenusByHrId(Integer hrid);

    List<MenuWithRole> getAllMenusWithRole();
}
