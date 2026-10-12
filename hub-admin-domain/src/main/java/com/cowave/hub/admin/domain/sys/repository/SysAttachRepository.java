package com.cowave.hub.admin.domain.sys.repository;

import com.cowave.hub.admin.domain.sys.enums.AttachType;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cowave.hub.admin.domain.sys.entity.SysAttach;
import com.cowave.hub.admin.domain.sys.entity.SysAttachOwner;
import com.cowave.hub.admin.domain.sys.repository.facade.SysAttachRepositoryFacade;

import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysAttachRepository extends SysAttachRepositoryFacade, IService<SysAttach> {

    /**
     * 逻辑删附件关联
     */
    void deleteAttachments(Integer tenantId, List<Long> ids, String operator, Date updateTime);

    /**
     * 保存附件关联
     */
    void saveOwner(SysAttachOwner owner);

    /**
     * 更新附件关联
     */
    boolean updateOwner(SysAttachOwner owner);

    /**
     * 物理删除指定宿主附件关联
     */
    void removeOwners(Integer tenantId, String ownerId, String ownerModule, List<Long> ids);

    /**
     * 删除无引用附件
     */
    List<SysAttach> removeUnreferenced(List<Long> attachIds);

    /**
     * 清理宿主附件关联，保留id指定的关联
     */
    void clearByOwner(String ownerId, String ownerModule, AttachType attachType, Long id, String operator, Date updateTime);

    /**
     * 逻辑删除指定宿主附件关联
     */
    void deleteOwners(String ownerId, String ownerModule, AttachType attachType, List<Long> ids, String operator, Date updateTime);
}
