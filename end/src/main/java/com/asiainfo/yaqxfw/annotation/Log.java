package com.asiainfo.yaqxfw.annotation;

import java.lang.annotation.*;

/**
 * @author kms
 * @date 2022-03-2022/4/13 14:09
 * @description
 */


@Target(ElementType.METHOD) //注解放置的目标位置,METHOD是可注解在方法级别上
@Retention(RetentionPolicy.RUNTIME) //注解在哪个阶段执行
@Documented
public @interface Log {

    String operModule() default ""; // 操作模块

    String operType() default "";  // 操作业务
}
