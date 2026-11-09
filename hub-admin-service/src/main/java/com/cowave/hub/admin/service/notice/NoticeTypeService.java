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
package com.cowave.hub.admin.service.notice;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeType;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeTypeCreate;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeTypeUpdate;

/**
 * @author shanhuiming
 */
public interface NoticeTypeService {

    /**
     * 列表
     */
    Page<SysNoticeType> list(String keyword, long pageIndex, long pageSize);

    /**
     * 新增
     */
    void create(NoticeTypeCreate typeCreate);

    /**
     * 修改
     */
    void update(NoticeTypeUpdate typeUpdate);

    /**
     * 删除
     */
    void delete(Long id);

}
