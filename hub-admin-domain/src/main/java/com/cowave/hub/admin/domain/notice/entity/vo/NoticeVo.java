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
package com.cowave.hub.admin.domain.notice.entity.vo;

import com.cowave.hub.admin.domain.notice.entity.SysNotice;
import com.cowave.hub.admin.domain.rbac.entity.dto.DeptNameDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.RoleNameDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.UserNameDto;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

import java.util.List;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class NoticeVo extends SysNotice {

    /**
     * 关联附件id
     */
    private List<Long> ownerAttachIds;

    /**
     * 已选接收人
     */
    private List<UserNameDto> userOptions;

    /**
     * 已选部门
     */
    private List<DeptNameDto> deptOptions;

    /**
     * 已选角色
     */
    private List<RoleNameDto> roleOptions;

    public static NoticeVo fromNotice(SysNotice notice, List<Long> ownerAttachIds) {
        NoticeVo vo = new NoticeVo();
        BeanUtils.copyProperties(notice, vo);
        vo.setOwnerAttachIds(ownerAttachIds);
        return vo;
    }
}
