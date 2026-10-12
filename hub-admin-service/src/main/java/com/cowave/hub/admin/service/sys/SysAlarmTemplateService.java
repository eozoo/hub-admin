package com.cowave.hub.admin.service.sys;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmTemplate;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmTemplateCreate;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmTemplateUpdate;
import com.cowave.hub.admin.domain.sys.entity.query.AlarmTemplateQuery;
import com.cowave.hub.admin.domain.sys.entity.vo.AlarmTemplateOptionVo;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysAlarmTemplateService {

    /**
     * 列表
     */
    Page<SysAlarmTemplate> list(AlarmTemplateQuery query, long pageIndex, long pageSize);

    /**
     * 详情
     */
    SysAlarmTemplate info(Long id);

    /**
     * 新增
     */
    void create(AlarmTemplateCreate templateCreate);

    /**
     * 修改
     */
    void update(AlarmTemplateUpdate templateUpdate);

    /**
     * 删除
     */
    void delete(Long id);

    /**
     * 模板选项
     */
    List<AlarmTemplateOptionVo> options(String keyword);

}

