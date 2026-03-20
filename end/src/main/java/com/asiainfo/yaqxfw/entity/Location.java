package com.asiainfo.yaqxfw.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @author kms
 * @date 2022-09-2022/9/7 10:12
 * @description
 */


@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class Location {

    private String country;
    private String province;
    private String city;
    private String district;
}
