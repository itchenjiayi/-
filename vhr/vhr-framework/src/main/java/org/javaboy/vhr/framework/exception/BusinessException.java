package org.javaboy.vhr.framework.exception;

/**
 * 业务异常。
 *
 * <p>用来表示"业务规则不满足"，例如"用户名已存在""权限组已分配，无法删除"。
 * 这类问题不是系统故障，而是要提示给前端用户的正常失败结果。
 *
 * <p>设计要点：
 * <ul>
 *   <li>继承 {@link RuntimeException}（非受检）。这样：
 *       <ul>
 *         <li>Service 方法不必在签名上写 throws，调用方也不被强制 catch；</li>
 *         <li>被 {@code @Transactional} 拦截时，默认就会触发回滚
 *             （事务默认只对 RuntimeException / Error 回滚）。</li>
 *       </ul>
 *   </li>
 *   <li>只携带 message（提示文案）和可选 cause（底层原因）。
 *       最终由 {@code GlobalExceptionHandler} 转成 {@code RespBean.error(message)}。</li>
 * </ul>
 *
 * <p>用法：Service 里遇到业务失败直接 {@code throw new BusinessException("xxx失败")}，
 * 不要再用 {@code return RespBean.error(...)} 把失败当成正常返回值。
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
