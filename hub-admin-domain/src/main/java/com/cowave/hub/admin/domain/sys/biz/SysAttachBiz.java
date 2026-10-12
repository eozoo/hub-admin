package com.cowave.hub.admin.domain.sys.biz;

import com.cowave.hub.admin.domain.sys.enums.AttachType;
import com.cowave.hub.admin.domain.sys.entity.SysAttach;
import com.cowave.hub.admin.domain.sys.entity.SysAttachOwner;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysAttachBiz {

    /**
     * 获取图片流
     */
    void image(HttpServletResponse response, SysAttach attach) throws Exception;

    /**
     * 上传
     */
    void upload(MultipartFile file, SysAttach attach, SysAttachOwner owner) throws Exception;

    /**
     * 下载
     */
    void download(HttpServletResponse response, SysAttach attach) throws Exception;

    /**
     * 预览
     */
    String preview(SysAttach attach) throws Exception;

    /**
     * 删除附件关联，保留共享文件
     */
    void delete(Integer tenantId, List<Long> ids, String operator, Date updateTime);

    /**
     * 绑定指定宿主附件
     */
    void bindOwner(Long id, String ownerId, String ownerModule, AttachType attachType, String operator, Date updateTime);

    /**
     * 物理删除指定宿主附件关联，清理无引用文件
     */
    void removeOwners(Integer tenantId, String ownerId, String ownerModule, List<Long> ids);

    /**
     * 清理宿主附件关联，保留id指定的关联
     */
    void clearByOwner(String ownerId, String ownerModule, AttachType attachType, Long id, String operator, Date updateTime);

    /**
     * 预览宿主最新附件
     */
    String previewLatestByOwner(String ownerId, String ownerModule, AttachType attachType) throws Exception;

    /**
     * 保留宿主最近的附件
     */
    void reserveByOwner(String ownerId, String ownerModule, AttachType attachType, int reserve, String operator, Date updateTime);
}
