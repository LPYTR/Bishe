package com.asiainfo.yaqxfw.service.iot;

import com.asiainfo.yaqxfw.util.AjaxResult;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * 闭环管理--各类灾害预警回执
 * @author hjg
 * @since 2024-07-06
 */
public interface DisasterWarningService {
    /**
     * 地灾预警
     */
    AjaxResult getGroundDisaster(Date start, Date end, String productArea, String productType);
    /**
     * 降水短临预警回执(山洪 or 地灾)
     */
    AjaxResult getRainDisaster(String productId, String type);
}
