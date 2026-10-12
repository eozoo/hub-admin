package com.cowave.hub.admin.domain.notice.biz;

import com.cowave.hub.admin.domain.notice.entity.SysNoticeType;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeTypeChannel;

/**
 * @author shanhuiming
 */
public interface NoticeTypeBiz {

    /**
     * 新增
     */
    void create(SysNoticeType type);

    /**
     * 修改
     */
    void update(SysNoticeType type);

    /**
     * 删除
     */
    void delete(Integer tenantId, Long id);

    /**
     * 修改渠道策略
     */
    void updatePolicy(SysNoticeTypeChannel channel);

}
