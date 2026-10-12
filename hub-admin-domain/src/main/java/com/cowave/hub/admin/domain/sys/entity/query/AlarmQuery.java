package com.cowave.hub.admin.domain.sys.entity.query;

import com.cowave.hub.admin.domain.sys.enums.AlarmLevel;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.Date;
import com.cowave.hub.admin.domain.sys.enums.AlarmStatus;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class AlarmQuery {

    /**
     * 告警类型id
     */
    private Long alarmTypeId;

    /**
     * 来源名称
     */
    private String sourceName;

    /**
     * 来源类型
     */
    private String sourceType;

    /**
     * 告警状态
     */
    private AlarmStatus alarmStatus;

    /**
     * 告警级别
     */
    private AlarmLevel alarmLevel;

    /**
     * 首次告警起始时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date beginTime;

    /**
     * 首次告警结束时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

}
