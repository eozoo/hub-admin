package com.cowave.hub.admin.domain.sys.repository.facade;

import com.cowave.hub.admin.domain.sys.enums.AttachType;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.SysAttach;
import com.cowave.hub.admin.domain.sys.entity.SysAttachOwner;
import com.cowave.hub.admin.domain.sys.entity.pto.AttachPto;
import com.cowave.hub.admin.domain.sys.entity.query.AttachQuery;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysAttachRepositoryFacade {

    /**
     * MD5匿名访问图片
     */
    SysAttach queryPublicImageByMd5(String md5);

    /**
     * ID查询
     */
    AttachPto queryById(Integer tenantId, Long id);

    /**
     * ID批量查询
     */
    List<AttachPto> queryByIds(Integer tenantId, List<Long> ids);

    /**
     * 列表
     */
    Page<AttachPto> queryList(Integer tenantId, AttachQuery query, long pageIndex, long pageSize);

    /**
     * 宿主附件列表
     */
    List<AttachPto> queryByOwner(String ownerId, String ownerModule, AttachType attachType);

    /**
     * 批量查询宿主附件
     */
    List<AttachPto> queryByOwners(List<String> ownerIds, String ownerModule, AttachType attachType);

    /**
     * 查询宿主最新附件
     */
    AttachPto queryLatestByOwner(String ownerId, String ownerModule, AttachType attachType);

    /**
     * 按MD5查询附件
     */
    SysAttach queryByMd5(Integer tenantId, String md5);

    /**
     * 查询附件关联
     */
    SysAttachOwner queryOwner(Long id);

    /**
     * 按创建时间倒序查询宿主附件关联ID
     */
    List<Long> queryOwnerIds(String ownerId, String ownerModule, AttachType attachType);

    /**
     * 按访问标识查询附件关联
     */
    SysAttachOwner queryOwnerByAccessKey(String accessKey);

}
