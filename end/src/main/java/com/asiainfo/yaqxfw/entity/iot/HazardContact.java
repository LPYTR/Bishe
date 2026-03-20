package com.asiainfo.yaqxfw.entity.iot;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author Shi
 * @version 1.0
 * @description: 隐患点联系人
 * @date 2024/7/6 21:20
 */
@Data
@AllArgsConstructor
public class HazardContact {
    private String name;
    private String tel;
    private String county;
    private String town;
    private String village;
    private String street;
    private String position;
    private String confirm;
}
