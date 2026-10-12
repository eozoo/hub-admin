package com.cowave.hub.admin.domain.sys.store;

import com.cowave.hub.admin.domain.sys.entity.SysAttach;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author shanhuiming
 */
public interface SysAttachStore {

    /**
     * 获取图片流
     */
    void image(HttpServletResponse response, SysAttach attach) throws Exception;

    /**
     * 上传
     */
    void upload(MultipartFile file, SysAttach attach) throws Exception;

    /**
     * 下载
     */
    void download(HttpServletResponse response, SysAttach attach) throws Exception;

    /**
     * 删除
     */
    void delete(SysAttach attach);

    /**
     * 预览
     */
    String preview(SysAttach attach) throws Exception;
}
