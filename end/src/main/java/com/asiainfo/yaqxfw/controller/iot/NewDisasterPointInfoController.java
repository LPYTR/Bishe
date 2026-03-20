package com.asiainfo.yaqxfw.controller.iot;

import com.asiainfo.yaqxfw.annotation.Log;
import com.asiainfo.yaqxfw.entity.NewDisasterPointInfo;
import com.asiainfo.yaqxfw.service.iot.NewDisasterPointInfoService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


/**
 * @author GZX
 * @since 2024.8.19
 *
 */

@Slf4j
@RestController
@RequestMapping("/newDisasterPoint")
public class NewDisasterPointInfoController {

    @Autowired
    private NewDisasterPointInfoService newDisasterPointInfoService;


    @GetMapping("/list")
    public AjaxResult list(@RequestParam("pageNum") Integer pageNum,
                           @RequestParam("pageSize") Integer pageSize,
                           @RequestParam(required = false, value = "city") String city,
                           @RequestParam(required = false, value = "county") String county,
                           @RequestParam(required = false, value = "town") String town,
                           @RequestParam(required = false, value = "type") String type,
                           @RequestParam(required = false, value = "condition") String condition,
                           @RequestParam(required = false, value = "content") String content) {
        return newDisasterPointInfoService.list(pageNum, pageSize, city, county, town, type, condition, content);
    }

    /**
     * 新增灾害点或者隐患点
     *
     * @param newDisasterPointInfo
     * @return
     */
    @PostMapping("/add")
    @ResponseBody
    @Log(operModule = "灾害点或隐患点模块", operType = "增加数据")
    public AjaxResult add(NewDisasterPointInfo newDisasterPointInfo) {
        log.info("新增灾害点或隐患点");
        return newDisasterPointInfoService.add(newDisasterPointInfo);
    }

    /**
     * 查询责任人
     *
     * @return
     */
    @GetMapping("/selectResponsiblePerson")
    @Log(operModule = "灾害点或隐患点模块", operType = "查询责任人")
    public AjaxResult findResponsiblePerson(@RequestParam(value = "sid") String sid,
                                            @RequestParam(value = "type") String type) {
        log.info("查询责任人");
        return newDisasterPointInfoService.selectResponsiblePerson(sid, type);
    }

    /**
     * 删除数据
     *
     * @param id
     * @return
     */
    @GetMapping("/del")
    @Log(operModule = "灾害点或隐患点模块", operType = "删除数据")
    public AjaxResult del(@RequestParam("id") Integer id) {
        log.info("删除删除灾害点或隐患点");
        return newDisasterPointInfoService.del(id);
    }

    /**
     * 修改数据
     *
     * @param newDisasterPointInfo
     * @return
     */
    @PostMapping("/update")
    @ResponseBody
    @Log(operModule = "灾害点或隐患点模块", operType = "修改数据")
    public AjaxResult modify(NewDisasterPointInfo newDisasterPointInfo) {
        log.info("更新灾害点或隐患点数据");
        return newDisasterPointInfoService.modify(newDisasterPointInfo);
    }

    /**
     * 查找待选人员
     *
     */
    @GetMapping("/findUnSelectedPeople")
    @ResponseBody
    @Log(operModule = "查找待选人员", operType = "查询数据")
    public AjaxResult findUnSelectedPeople(@RequestParam(required = true, value = "county") String county,
                                           @RequestParam(required = true, value = "town") String town,
                                           @RequestParam(required = true, value = "type") String type) {
        log.info("更新灾害点或隐患点数据");
        return newDisasterPointInfoService.selectPerson(county, town, type);
    }
}
