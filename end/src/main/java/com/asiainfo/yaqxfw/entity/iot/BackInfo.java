package com.asiainfo.yaqxfw.entity.iot;


import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 *
 * @author GZX
 * @since 2024.7.9
 */

@Data
public class BackInfo implements Serializable {

    private String name;

    private String duty;

    private String tel;

    private String county;

    private String town;

    private String village;

    private String type;

    private String sgroup;

    private String unit;

    private Date confirmTime;

    private String confirmType;


}
