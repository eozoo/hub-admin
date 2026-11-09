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
package com.cowave.hub.admin.domain.sys.entity;

import com.cowave.hub.admin.domain.sys.enums.OperationStatus;
import com.cowave.zoo.framework.access.security.AccessInfo;
import com.cowave.zoo.framework.access.operation.OperationInfo;
import com.cowave.zoo.framework.helper.es.HitEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import java.util.Date;

/**
 * 操作日志
 *
 * @author shanhuiming
 */
@Getter
@Setter
public class SysOperation implements HitEntity {

    /**
     * 索引名称
     */
    public static final String INDEX_NAME = "sys_operation_log";

    /**
     * 日志id
     */
    private String id;

    /**
     * 操作模块
     */
    private String opModule;

    /**
     * 操作类型
     */
    private String opType;

    /**
     * 操作动作
     */
    private String opAction;

    /**
     * 操作时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date opTime;

    /**
     * 操作结果
     */
    private OperationStatus opStatus;

    /**
     * 访问IP
     */
    private String ip;

    /**
     * 请求地址
     */
    private String url;

    /**
     * 请求参数
     */
    private Object request;

    /**
     * 操作描述
     */
    private String opDesc;

    /**
     * 数据快照
     */
    private Object opContent;

    /**
     * 响应内容
     */
    private Object response;

    /**
     * 操作人及租户信息
     */
    private AccessInfo access;

    public static SysOperation fromOperation(OperationInfo opInfo) {
        SysOperation operation = new SysOperation();
        operation.setOpModule(opInfo.getOpModule());
        operation.setOpType(opInfo.getOpType());
        operation.setOpAction(opInfo.getOpAction());
        operation.setOpDesc(opInfo.getDesc());
        operation.setOpContent(opInfo.getOpContent());
        operation.setOpStatus(opInfo.isSuccess() ? OperationStatus.SUCCESS : OperationStatus.FAILED);
        return operation;
    }

}
