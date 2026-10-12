package com.cowave.hub.admin.domain.sys.entity.query;

import com.cowave.hub.admin.domain.sys.enums.OperationStatus;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.Date;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class OperationQuery {

    /**
     * 操作模块
     */
    private String opModule;

    /**
     * 操作类型
     */
    private String opType;

    /**
     * 操作人
     */
    private String opUser;

    /**
     * 操作结果
     */
    private OperationStatus opStatus;

    /**
     * 开始时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date beginTime;

    /**
     * 结束时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;
}
