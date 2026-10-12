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
package com.cowave.hub.admin.service.auth;

import cn.hutool.core.lang.tree.Tree;
import com.cowave.hub.admin.domain.auth.entity.command.ApiTokenCreate;
import com.cowave.hub.admin.domain.auth.entity.vo.ApiTokenVo;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface ApiTokenService {

    /**
     * Api令牌权限集
     */
    List<Tree<Integer>> getApiTree();

    /**
     * Api令牌列表
     */
    List<ApiTokenVo> listApiToken();

    /**
     * 创建Api令牌
     */
    String createApiToken(ApiTokenCreate tokenCreate);

    /**
     * 删除Api令牌
     */
    void deleteApiToken(Integer tokenId);

}
