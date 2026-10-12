package com.cowave.hub.admin.domain.sys.entity.vo;

import com.cowave.hub.admin.domain.sys.entity.SysModule;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class ModuleTreeVo {

    /**
     * 模块编码
     */
    private String key;

    /**
     * 模块名称
     */
    private String label;

    /**
     * 子模块
     */
    private List<ModuleTreeVo> children = new ArrayList<>();

    public static ModuleTreeVo fromModule(SysModule module) {
        ModuleTreeVo view = new ModuleTreeVo();
        view.setKey(module.getModuleCode());
        view.setLabel(module.getModuleName());
        return view;
    }
}
