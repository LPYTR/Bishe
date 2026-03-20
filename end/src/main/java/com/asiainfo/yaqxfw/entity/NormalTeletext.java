package com.asiainfo.yaqxfw.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 普通模式图文列表
 * </p>
 *
 * @author kms
 * @since 2022-08-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class NormalTeletext implements Serializable {

    private static final long serialVersionUID=1L;

    /**
     * 图文ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 图文名称
     */
    private String name;

    /**
     * 图文类型，即五大类中的一类
     */
    private String type;

    /**
     * 内容详情的url地址
     */
    private String detailUrl;

    /**
     * 增加时间
     */
    private Date insertTime;


}
