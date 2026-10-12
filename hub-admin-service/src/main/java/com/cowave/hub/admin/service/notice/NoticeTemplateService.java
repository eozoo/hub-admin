package com.cowave.hub.admin.service.notice;

import com.cowave.hub.admin.domain.notice.entity.SysNoticeTemplate;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeTemplateCreate;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeTemplateUpdate;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface NoticeTemplateService {

    /**
     * 列表
     */
    List<SysNoticeTemplate> list(Long typeId, NoticeChannelType channelType);

    /**
     * 新增
     */
    void create(NoticeTemplateCreate templateCreate);

    /**
     * 修改
     */
    void update(NoticeTemplateUpdate templateUpdate);

    /**
     * 删除
     */
    void delete(Long id);
}
