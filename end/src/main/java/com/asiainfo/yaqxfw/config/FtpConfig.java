package com.asiainfo.yaqxfw.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author kms
 * @date 2022-08-2022/8/24 9:37
 * @description
 */

@Data
@Component
@ConfigurationProperties(prefix = "ftp")
public class FtpConfig {

    private String ip;

    private int port;

    private String user;

    private String password;

    private String localTmpDir;

}
