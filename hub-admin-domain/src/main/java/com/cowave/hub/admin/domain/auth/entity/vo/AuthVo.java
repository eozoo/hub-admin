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
/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */
package com.cowave.hub.admin.domain.auth.entity.vo;

import com.cowave.hub.admin.domain.rbac.entity.vo.Route;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class AuthVo {

    /**
     * 用户id
     */
    private Integer userId;

    /**
     * 用户名称
     */
    private String userName;

    /**
     * 用户头像
     */
    private String avatar;

    /**
     * 当前租户id
     */
    private Integer tenantId;

    /**
     * 当前租户编码
     */
    private String tenantCode;

    /**
     * 当前租户名称
     */
    private String tenantTitle;

    /**
     * 当前租户 Logo
     */
    private String tenantLogo;

    /**
     * 是否需要修改密码
     */
    private Integer needChangePasswd;

    /**
     * 当前角色编码
     */
    private List<String> roles = new ArrayList<>();

    /**
     * 当前权限编码
     */
    private List<String> permissions = new ArrayList<>();

    /**
     * 当前动态菜单
     */
    private List<Route> menus = new ArrayList<>();
}
