package org.javaboy.vhr.framework.entity;

public class RespBean {
    private Integer status;//状态码 一般为200和500
    private String message;//提示文案
    private Object data;//业务数据 存的是对象 但返回前端会转成JSON

    //这次请求成功，具体什么成功看message和data。data里面装的是请求的东西
    public static RespBean ok(String message, Object data) {
        return new RespBean(200, message, data);
    }
    public static RespBean ok(String message) {
        return new RespBean(200, message, null);
    }

    //请求失败，data为原因
    public static RespBean error(String message, Object data) {
        return new RespBean(500, message, data);
    }
    public static RespBean error(String message) {
        return new RespBean(500, message, null);
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    private RespBean() {
    }

    private RespBean(Integer status, String message, Object data) {//给全部属性赋值
        this.status = status;
        this.message = message;
        this.data = data;
    }
}
/**
 * 统一响应信封（Response Envelope）：包装所有 Controller 接口的返回值。
 *
 * <p>结构固定为三部分：
 * <ul>
 *   <li>{@code status}  状态码，200 表示成功，500 表示失败</li>
 *   <li>{@code message} 提示文案，成功时说明做了什么，失败时说明为什么</li>
 *   <li>{@code data}    业务数据，成功时装请求结果，失败时装错误补充信息</li>
 * </ul>
 *
 * <p>设计要点：
 * <ul>
 *   <li>构造器私有，外部无法 new，只能通过 4 个静态工厂方法创建，
 *       从根本上杜绝 status 被乱填成 404、403 等意外值</li>
 *   <li>4 个工厂方法互为重载，data 可有可无，省去调用方到处 new 对象</li>
 *   <li>保留无参构造 + setter，保证 Jackson 能反序列化（用于 Redis 缓存场景）</li>
 *   <li>只在 Controller 层使用；Service 层抛出的异常由
 *       {@code @RestControllerAdvice} 全局异常处理器统一捕获并转成 error 响应</li>
 * </ul>
 */