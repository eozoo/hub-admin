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
package com.cowave.hub.admin.domain.auth.entity.vo;

import com.cowave.hub.admin.domain.auth.enums.ProviderCode;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.cowave.hub.admin.domain.auth.entity.SysAuthIdentity;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class IdentityBindingVo {

    /**
     * 认证方编码
     */
    private ProviderCode providerCode;

    /**
     * 启用状态
     */
    private EnableStatus status;

    /**
     * 是否已绑定
     */
    private boolean bound;

    /**
     * 身份账号
     */
    private String userAccount;

    /**
     * 身份名称
     */
    private String userName;

    /**
     * 头像地址
     */
    private String userAvatar;

    /**
     * 邮箱
     */
    private String userEmail;

    /**
     * 绑定时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    public static IdentityBindingVo from(ProviderCode providerCode, EnableStatus status, SysAuthIdentity identity) {
        IdentityBindingVo binding = new IdentityBindingVo();
        binding.setProviderCode(providerCode);
        binding.setStatus(status);
        binding.setBound(identity != null);
        if (identity != null) {
            binding.setUserAccount(identity.getUserAccount());
            binding.setUserName(identity.getUserName());
            binding.setUserAvatar(identity.getUserAvatar());
            binding.setUserEmail(identity.getUserEmail());
            binding.setCreateTime(identity.getCreateTime());
        }
        return binding;
    }
}
