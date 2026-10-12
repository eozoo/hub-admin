package com.cowave.hub.admin.domain.notice.repository.facade;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeType;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeTypeChannel;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;

/**
 * @author shanhuiming
 */
public interface NoticeTypeRepositoryFacade {

    /**
     * 列表
     */
    Page<SysNoticeType> queryList(Integer tenantId, String keyword, long pageIndex, long pageSize);

    /**
     * 详情
     */
    SysNoticeType queryById(Integer tenantId, Long id);

    /**
     * 编码冲突
     */
    boolean codeConflict(Integer tenantId, String typeCode, Long excludeId);

    /**
     * 获取渠道策略
     */
    SysNoticeTypeChannel queryPolicy(Integer tenantId, Long typeId, NoticeChannelType channelType);

    /**
     * 按编码查询
     */
    SysNoticeType queryByCode(Integer tenantId, String typeCode);

}
