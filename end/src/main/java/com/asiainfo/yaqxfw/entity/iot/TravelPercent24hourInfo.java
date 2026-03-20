package com.asiainfo.yaqxfw.entity.iot;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author Shi
 * @version 1.0
 * @description:
 * @date 2024/8/22 17:18
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TravelPercent24hourInfo implements Serializable {
    /**
     *
     */
    private Integer id;

    /**
     *  景区名称
     */
    private String name;

    /**
     *  出逐小时概率预报
     */
    private List<String> sunrisePercent;

    /**
     * 日落
     */
    private List<String> sunsetPercent;

    /**
     * 云海
     */
    private List<String> seacloudsPercent;

    /**
     * 雪景
     */
    private List<String> snowPercent;
    /**
     * 星空
     */
    private List<String> starPercent;
    /**
     *
     */
    private String user;

    /**
     *
     */
    private List<String> date;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
