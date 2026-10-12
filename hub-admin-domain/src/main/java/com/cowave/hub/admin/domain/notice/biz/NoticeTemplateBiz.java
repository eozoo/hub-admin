package com.cowave.hub.admin.domain.notice.biz;

import com.cowave.hub.admin.domain.notice.entity.SysNoticeTemplate;

/**
 * @author shanhuiming
 */
public interface NoticeTemplateBiz {

    /**
     * 新增
     */
    void create(SysNoticeTemplate template);

    /**
     * 修改
     */
    void update(SysNoticeTemplate template);

    /**
     * 删除
     */
    void delete(Integer tenantId, Long id);
}
