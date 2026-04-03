package com.cloud.govern.common.annotation;

import java.lang.annotation.*;

/**
 * 审计日志注解
 * 标注在Controller方法上，自动记录操作日志
 *
 * @author cloud-govern
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AuditLog {

    /**
     * 操作描述
     */
    String value() default "";

    /**
     * 是否保存请求参数
     */
    boolean saveParams() default true;

    /**
     * 是否保存返回结果
     */
    boolean saveResult() default false;

}
