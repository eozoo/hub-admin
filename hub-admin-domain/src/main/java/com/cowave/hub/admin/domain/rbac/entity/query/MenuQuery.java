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
package com.cowave.hub.admin.domain.rbac.entity.query;

import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class MenuQuery {

    /**
     * 指定菜单id集合，用于导出当前筛选结果；空值表示不指定
     */
    private Set<Integer> menuIds;


    /**
     * 菜单名称
     */
    private String menuName;

    /**
     * 菜单状态
     */
    private EnableStatus menuStatus;
}
