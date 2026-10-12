package com.cowave.hub.admin.service.notice;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeType;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeTypeCreate;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeTypeUpdate;

/**
 * @author shanhuiming
 */
public interface NoticeTypeService {

    /**
     * 列表
     */
    Page<SysNoticeType> list(String keyword, long pageIndex, long pageSize);

    /**
     * 新增
     */
    void create(NoticeTypeCreate typeCreate);

    /**
     * 修改
     */
    void update(NoticeTypeUpdate typeUpdate);

    /**
     * 删除
     */
    void delete(Long id);

}
