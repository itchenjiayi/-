package org.javaboy.vhr.framework.entity;

import java.util.List;


/**
 * 分页响应体：包装"一页数据 + 总条数"。
 *
 * <p>它不直接作为接口返回值使用，而是作为 RespBean 里 data 字段的载荷，
 * 两者是【组合关系】（has-a），不是继承：
 * <pre>
 *   RespBean.ok("查询成功", new RespPageBean<>(total, list))
 *
 *   ↓ 序列化后前端收到
 *   {
 *     "status": 200,
 *     "message": "查询成功",
 *     "data": {
 *       "total": 105,      ← 总条数（数据库 COUNT(*) 的结果，跨所有页）
 *       "data": [ ... ]    ← 当前这一页的实际数据
 *     }
 *   }
 * </pre>
 *
 * <p>为什么要分页时要同时给"总数"？
 *   前端要靠 total 才能算出总页数（total / 每页条数）并画出分页条；
 *   只给这一页的数据，前端不知道后面还有没有下一页。
 *
 * <p>典型用法（注意 total 和 list 来自两条不同的 SQL）：
 * <pre>
 *   long total = mapper.countAll();                      // SELECT COUNT(*) ...
 *   List&lt;Order&gt; list = mapper.selectLimit(20);       // SELECT ... LIMIT 20
 *   return new RespPageBean&lt;&gt;(total, list);
 * </pre>
 */
public class RespPageBean {
    private Long total;//返回的总数：符合查询条件的【全部】记录数（不是本页条数，也不是页数）
    private List<?> data;//一页展示的数量：当前这一页的实际数据列表

    public Long getTotal() {
        return total;
    }

    public RespPageBean() {
    }

    public RespPageBean(Long total, List<?> data) {
        this.total = total;
        this.data = data;
    }

    public void setTotal(Long total) {
        this.total = total;
    }

    public List<?> getData() {
        return data;
    }

    public void setData(List<?> data) {
        this.data = data;
    }
}
