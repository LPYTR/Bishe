package com.asiainfo.yaqxfw.controller.iot;

import com.asiainfo.yaqxfw.entity.iot.Kepu;
import com.asiainfo.yaqxfw.entity.iot.KepuList;
import com.asiainfo.yaqxfw.service.iot.KepuService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 *
 * @author GZX
 * @since 2024.7.20
 *
 */

@RestController
@RequestMapping("/kepu")
public class KepuController {

    @Autowired
    private KepuService kepuService;

    public static byte[] hexStringToByteArray(String hexString) {
        int len = hexString.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(hexString.charAt(i), 16) << 4)
                    + Character.digit(hexString.charAt(i+1), 16));
        }
        return data;
    }

    public static String byteArrayToUTF8String(byte[] bytes) {
        return new String(bytes, StandardCharsets.UTF_8);
    }


    @PostMapping("getList")
    private AjaxResult getList(String code) {
        List<KepuList> list = kepuService.getList(code);
        for (KepuList kepuList : list) {
            System.out.println(kepuList.getTitle());
        }
        return AjaxResult.success().put("data", list);
    }

    @PostMapping("getById")
    private AjaxResult getById(int id) {
        Kepu res = kepuService.getById(id);
        byte[] bytes = hexStringToByteArray(res.getContent());
        // 解码为UTF-8字符串
        String content = byteArrayToUTF8String(bytes);
        res.setContent(content);
        return AjaxResult.success().put("data", res);
    }
}
