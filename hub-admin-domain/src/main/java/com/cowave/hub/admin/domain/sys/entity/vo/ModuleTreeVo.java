/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0.txt
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and limitations under the License.
 */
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
