package com.cowave.hub.admin.domain.notice.entity.vo;

import com.cowave.hub.admin.domain.notice.entity.SysNotice;
import com.cowave.hub.admin.domain.rbac2.entity.pto.DeptNamePto;
import com.cowave.hub.admin.domain.rbac2.entity.pto.RoleNamePto;
import com.cowave.hub.admin.domain.rbac2.entity.pto.UserNamePto;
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
    private List<UserNamePto> userOptions;

    /**
     * 已选部门
     */
    private List<DeptNamePto> deptOptions;

    /**
     * 已选角色
     */
    private List<RoleNamePto> roleOptions;

    public static NoticeVo fromNotice(SysNotice notice, List<Long> ownerAttachIds) {
        NoticeVo vo = new NoticeVo();
        BeanUtils.copyProperties(notice, vo);
        vo.setOwnerAttachIds(ownerAttachIds);
        return vo;
    }
}
