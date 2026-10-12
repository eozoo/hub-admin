package com.cowave.hub.admin.service.sys;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.SysConfig;
import com.cowave.hub.admin.domain.sys.entity.command.ConfigCreate;
import com.cowave.hub.admin.domain.sys.entity.command.ConfigUpdate;
import com.cowave.hub.admin.domain.sys.entity.command.ConfigStatusUpdate;
import com.cowave.hub.admin.domain.sys.entity.query.ConfigQuery;
import com.cowave.hub.admin.domain.sys.entity.vo.ConfigExportVo;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysConfigService {

    /**
     * 列表
     */
    Page<SysConfig> list(ConfigQuery query, long pageIndex, long pageSize);

    /**
     * 详情
     */
    SysConfig info(Integer id);

    /**
     * 新增
     */
    void create(ConfigCreate configCreate);

    /**
     * 删除
     */
    void delete(List<Integer> ids);

    /**
     * 修改
     */
    void update(ConfigUpdate configUpdate);

    /**
     * 修改状态
     */
    void updateStatus(ConfigStatusUpdate statusUpdate);

    /**
     * 导出
     */
    List<ConfigExportVo> export(ConfigQuery query);

    /**
     * 重置
     */
    void reset();

    /**
     * 获取当前租户配置值
     */
    <T> T queryConfigValue(String configKey);
}
