package com.cowave.hub.admin.domain.notice.repository.facade;

import com.cowave.hub.admin.domain.notice.entity.SysNoticeTemplate;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface NoticeTemplateRepositoryFacade {

    /**
     * 列表
     */
    List<SysNoticeTemplate> queryList(Integer tenantId, Long typeId, NoticeChannelType channelType);

    /**
     * 详情
     */
    SysNoticeTemplate queryById(Integer tenantId, Long id);

    /**
     * 编码冲突
     */
    boolean codeConflict(Integer tenantId, Long typeId, String templateCode, Long excludeId);

    /**
     * 按编码查询渠道启用模板
     */
    SysNoticeTemplate queryEnabledByCode(Integer tenantId, Long typeId, NoticeChannelType channelType, String templateCode);

}
