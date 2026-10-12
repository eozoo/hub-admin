package com.cowave.hub.admin.domain.notice.repository;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeType;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeTypeChannel;
import com.cowave.hub.admin.domain.notice.repository.facade.NoticeTypeRepositoryFacade;

/**
 * @author shanhuiming
 */
public interface NoticeTypeRepository extends NoticeTypeRepositoryFacade, IService<SysNoticeType> {

    /**
     * 修改
     */
    void updateType(SysNoticeType type);

    /**
     * 删除
     */
    void deleteType(Integer tenantId, Long id);

    /**
     * 新增渠道策略
     */
    void createPolicy(SysNoticeTypeChannel channel);

    /**
     * 修改渠道策略
     */
    void updatePolicy(SysNoticeTypeChannel channel);

}
