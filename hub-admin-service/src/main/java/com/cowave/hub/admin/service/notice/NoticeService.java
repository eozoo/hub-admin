package com.cowave.hub.admin.service.notice;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.notice.entity.SysNotice;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeMsg;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeCommentSwitch;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeCreate;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeUpdate;
import com.cowave.hub.admin.domain.notice.entity.query.NoticeQuery;
import com.cowave.hub.admin.domain.notice.entity.vo.NoticeVo;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface NoticeService {

    /**
     * 列表
     */
    Page<SysNotice> list(NoticeQuery query, long pageIndex, long pageSize);

    /**
     * 详情
     */
    NoticeVo info(Long id);

    /**
     * 新增
     */
    Long add(NoticeCreate noticeCreate);

    /**
     * 删除
     */
    void delete(List<Long> ids);

    /**
     * 修改
     */
    void edit(NoticeUpdate noticeUpdate);

    /**
     * 发布
     */
    void publish(Long id);

    /**
     * 已读情况
     */
    Page<SysNoticeMsg> readers(Long noticeId, long pageIndex, long pageSize);

    /**
     * 互动开关
     */
    void updateInteraction(NoticeCommentSwitch commentSwitch);
}
