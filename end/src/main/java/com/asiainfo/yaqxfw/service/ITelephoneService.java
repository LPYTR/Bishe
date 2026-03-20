package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.Telephone;
import com.asiainfo.yaqxfw.entity.WebUser;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.baomidou.mybatisplus.extension.service.IService;
import org.aspectj.weaver.loadtime.Aj;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author LinPeng
 * @since 2022-08-12
 */
public interface ITelephoneService extends IService<Telephone> {
    WebUser getWebUserByUsername(String username);

    AjaxResult list(Integer pageNum, Integer pageSize, String telephoneNumber, String name, String city, String county,
                    String town, String type, String rainforcastConfirmType, String productConfirmType);

    AjaxResult setUserPermissions(String telephoneNumber, Integer permissions);

    AjaxResult addUser(Telephone telephone);

    AjaxResult modifyUserInfo(Telephone telephone, String phone, String oldeType);

    AjaxResult delUser(String tel, String type);

    void importUsers(MultipartFile multipartFilem, HttpServletResponse response);

    List<Telephone> getPhones(String tel);

    AjaxResult getType();

    AjaxResult getTypeOfSgroup();

    AjaxResult getProductZone();

    AjaxResult allDeleteList(List<Telephone> telephoneslist);


}
