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
package com.cowave.hub.admin.service.rbac;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.rbac.entity.command.AccountCreate;
import com.cowave.hub.admin.domain.rbac.entity.command.AccountPasswdUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.AccountStatusUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.AccountUpdate;
import com.cowave.hub.admin.domain.rbac.entity.vo.AccountVo;
import com.cowave.hub.admin.domain.rbac.entity.query.AccountQuery;
import com.cowave.hub.admin.domain.rbac.entity.vo.AccountExportVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.AccountImportVo;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface AccountService {

    /**
     * 列表
     */
    Page<AccountVo> list(AccountQuery query, long pageIndex, long pageSize);

    /**
     * 详情
     */
    AccountVo info(Integer userId);

    /**
     * 新增
     */
    void create(AccountCreate accountCreate);

    /**
     * 修改
     */
    void update(AccountUpdate accountUpdate);

    /**
     * 修改状态
     */
    void updateStatus(AccountStatusUpdate statusUpdate);

    /**
     * 修改密码
     */
    void updatePasswd(AccountPasswdUpdate passwdUpdate);

    /**
     * 注销
     */
    void delete(List<Integer> userIds);

    /**
     * 导入
     */
    void importAccounts(List<AccountImportVo> accounts, boolean updateSupport);

    /**
     * 导出
     */
    List<AccountExportVo> export(AccountQuery query);

}
