package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.Town;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.baomidou.mybatisplus.extension.service.IService;
import org.aspectj.weaver.loadtime.Aj;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author LinPeng
 * @since 2022-08-12
 */
public interface ITownService extends IService<Town> {

    AjaxResult selectAll();

    AjaxResult selectCounty(String county);

    AjaxResult selectAllCounty();

    AjaxResult selectTownsByCounty(String county);
}
