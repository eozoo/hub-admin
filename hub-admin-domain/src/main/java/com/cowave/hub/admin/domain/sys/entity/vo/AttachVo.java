package com.cowave.hub.admin.domain.sys.entity.vo;

import com.cowave.hub.admin.domain.sys.entity.SysAttach;
import com.cowave.hub.admin.domain.sys.entity.SysAttachOwner;
import com.cowave.hub.admin.domain.sys.entity.pto.AttachPto;
import com.cowave.zoo.tools.Converts;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class AttachVo extends AttachPto {

    /**
     * 预览地址
     */
    private String viewUrl;

    public static AttachVo fromAttach(AttachPto attach) {
        return Converts.copyProperties(attach, AttachVo.class);
    }

    public static AttachVo fromAttach(SysAttach attach, SysAttachOwner owner) {
        AttachVo vo = Converts.copyProperties(attach, AttachVo.class);
        Converts.copyProperties(owner, vo);
        return vo;
    }
}
