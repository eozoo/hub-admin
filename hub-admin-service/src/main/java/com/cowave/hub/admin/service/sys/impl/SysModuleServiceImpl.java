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
package com.cowave.hub.admin.service.sys.impl;

import com.cowave.hub.admin.domain.sys.entity.SysModule;
import com.cowave.hub.admin.domain.sys.entity.vo.ModuleTreeVo;
import com.cowave.hub.admin.domain.sys.repository.facade.SysModuleRepositoryFacade;
import com.cowave.hub.admin.service.sys.SysModuleService;
import com.cowave.zoo.framework.access.Access;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @author shanhuiming
 */
@Service
@RequiredArgsConstructor
public class SysModuleServiceImpl implements SysModuleService {

    private final SysModuleRepositoryFacade moduleRepositoryFacade;

    @Override
    public Collection<ModuleTreeVo> tree() {
        List<SysModule> modules = moduleRepositoryFacade.queryList(Access.tenantId());
        Map<String, ModuleTreeVo> nodes = new LinkedHashMap<>();
        for (SysModule module : modules) {
            nodes.put(module.getModuleCode(), ModuleTreeVo.fromModule(module));
        }
        List<ModuleTreeVo> roots = new ArrayList<>();
        for (SysModule module : modules) {
            ModuleTreeVo node = nodes.get(module.getModuleCode());
            ModuleTreeVo parent = nodes.get(module.getParentCode());
            if (parent == null) {
                roots.add(node);
            } else {
                parent.getChildren().add(node);
            }
        }
        return roots;
    }
}
