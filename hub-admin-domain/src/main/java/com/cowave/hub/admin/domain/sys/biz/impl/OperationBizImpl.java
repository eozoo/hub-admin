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
package com.cowave.hub.admin.domain.sys.biz.impl;

import com.cowave.hub.admin.domain.sys.biz.OperationBiz;
import com.cowave.hub.admin.domain.sys.entity.bo.OperationScopeBo;
import com.cowave.hub.admin.domain.sys.entity.SysOperation;
import com.cowave.hub.admin.domain.sys.repository.OperationRepository;
import com.cowave.zoo.framework.access.annotation.SensitiveSerializerModifier;
import com.cowave.zoo.tools.Converts;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.Set;
import java.util.Locale;
import org.springframework.stereotype.Component;
import java.util.List;

/**
 * @author shanhuiming
 */
@Component
public class OperationBizImpl implements OperationBiz {
    private static final Set<String> SENSITIVE_FIELDS = Set.of(
            "password", "passwd", "userpasswd", "oldpassword", "newpassword", "oldpasswd", "newpasswd",
            "secret", "clientsecret", "token", "idtoken", "accesstoken", "refreshtoken", "authorization",
            "mfa", "mfatoken", "mfacode", "registertoken", "passwdhash");

    private final OperationRepository operationRepository;
    private final ObjectMapper snapshotMapper;

    public OperationBizImpl(OperationRepository operationRepository, ObjectMapper objectMapper) {
        this.operationRepository = operationRepository;
        SimpleModule module = new SimpleModule();
        module.setSerializerModifier(new SensitiveSerializerModifier());
        this.snapshotMapper = objectMapper.copy().registerModule(module);
    }

    @Override
    public void delete(OperationScopeBo scope, List<String> ids) {
        operationRepository.delete(scope, ids);
    }

    @Override
    public void clean(OperationScopeBo scope) {
        operationRepository.clean(scope);
    }

    @Override
    public void save(SysOperation operation) {
        // 只脱敏日志副本，不能改写仍会返回给客户端的响应或业务对象。
        SysOperation snapshot = Converts.copyProperties(operation, SysOperation.class);
        snapshot.setRequest(maskSensitive(snapshotMapper.valueToTree(operation.getRequest())));
        snapshot.setOpContent(maskSensitive(snapshotMapper.valueToTree(operation.getOpContent())));
        snapshot.setResponse(maskSensitive(snapshotMapper.valueToTree(operation.getResponse())));
        operationRepository.save(snapshot);
    }

    private JsonNode maskSensitive(JsonNode node) {
        if (node.isObject()) {
            ObjectNode object = (ObjectNode) node;
            object.fields().forEachRemaining(field -> {
                String name = field.getKey().replace("_", "").replace("-", "").toLowerCase(Locale.ROOT);
                if (SENSITIVE_FIELDS.contains(name) && !field.getValue().isNull()) {
                    object.put(field.getKey(), "******");
                } else {
                    maskSensitive(field.getValue());
                }
            });
        } else if (node.isArray()) {
            node.forEach(this::maskSensitive);
        }
        return node;
    }
}
