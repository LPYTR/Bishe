package com.asiainfo.yaqxfw.util;

import com.asiainfo.yaqxfw.config.FtpConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPFile;
import org.apache.commons.net.ftp.FTPReply;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.Charset;

/**
 * @author kms
 * @date 2022-08-2022/8/23 15:53
 * @description
 */

@Component
@Slf4j
public class FtpUtils {


    @Resource
    private FtpConfig ftpConfig;


    /**
     * 获取指定Ftp文件夹的全部文件列表
     *
     * @param folderPath ftp文件夹路径
     * @return
     */
    public FTPFile[] getFileList(String folderPath, String controlCode, String fileCode) {
        FTPClient ftp = getFTPClient(controlCode, fileCode);
        if (ftp == null) {
            return null;
        }
        try {
            //切换到文件目录
            ftp.changeWorkingDirectory(folderPath);
            //获取文件集合
            FTPFile[] files = ftp.listFiles();
            return files;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            closeFtp(ftp);
        }
    }


    /**
     * 文件下载
     *
     * @param parentPath  文件在ftp上级路径
     * @param ftpFileName 文件在ftp名称
     * @param localPath   下载本地磁盘路径
     * @return
     */
    public Boolean downLoad(String parentPath, String ftpFileName, String localPath, String controlCode, String fileCode) {
        FTPClient ftp = getFTPClient(controlCode, fileCode);
        if (ftp == null) {
            return false;
        }

        OutputStream os = null;
        try {
            ftp.changeWorkingDirectory(parentPath);
            File dest = new File(localPath + ftpFileName);
            //根据文件名称获取输入流
            //写入本地文件目录
            os = new FileOutputStream(dest);
            ftp.retrieveFile(new String(ftpFileName.getBytes(controlCode), "utf-8"), os);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (os != null) {
                    os.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            closeFtp(ftp);
        }
    }


    /**
     * 文件删除
     *
     * @param parentPath  文件在ftp上级路径
     * @param ftpFileName 文件在ftp名称
     * @return
     */
    public Boolean delete(String parentPath, String ftpFileName, String controlCode, String fileCode) {
        FTPClient ftp = getFTPClient(controlCode, fileCode);
        if (ftp == null) {
            return false;
        }
        try {
            ftp.changeWorkingDirectory(parentPath);
            if (ftp.deleteFile(new String(ftpFileName.getBytes(controlCode), "utf-8"))) {
                log.info(ftpFileName + "文件删除成功");
            } else {
                log.error(ftpFileName + "文件删除失败");
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            closeFtp(ftp);
        }
    }


    /**
     * 获取Ftp客户端对象
     *
     * @return
     */
    private FTPClient getFTPClient(String controlCode, String fileCode) {
        try {
            FTPClient ftpClient = new FTPClient();
            //设置编码
            if (StringUtils.isNotBlank(controlCode)) {
                ftpClient.setControlEncoding(controlCode);
            } else {
                ftpClient.setControlEncoding("UTF-8");
            }
            if (StringUtils.isNotBlank(fileCode)) {
                ftpClient.setCharset(Charset.forName(fileCode));
            } else {
                ftpClient.setCharset(Charset.forName("UTF-8"));
            }
            //默认超时时间
            ftpClient.setDefaultTimeout(30000);
            //连接超时时间
            ftpClient.setConnectTimeout(30000);
            //传输超时时间
            ftpClient.setDataTimeout(30000);
            //用户名密码登录
            ftpClient.connect(ftpConfig.getIp(), ftpConfig.getPort());
            ftpClient.setRemoteVerificationEnabled(false);
            ftpClient.enterLocalPassiveMode();
            ftpClient.setFileType(FTPClient.BINARY_FILE_TYPE);
            ftpClient.setBufferSize(10240);
            // socket连接，设置socket连接超时时间
            ftpClient.setSoTimeout(30000);
            ftpClient.login(ftpConfig.getUser(), ftpConfig.getPassword());
            //校验响应码
            if (!FTPReply.isPositiveCompletion(ftpClient.getReplyCode())) {
                ftpClient.disconnect();
                return null;
            }
            return ftpClient;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }


    /**
     * 关闭Ftp客户端
     *
     * @param ftp
     */
    private static void closeFtp(FTPClient ftp) {
        try {
            if (ftp != null) {
                ftp.logout();
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (ftp != null) {
                    ftp.disconnect();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

}
