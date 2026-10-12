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
package com.cowave.hub.admin.infra.notice.sender;

import com.corundumstudio.socketio.SocketIOClient;
import com.corundumstudio.socketio.SocketIONamespace;
import com.corundumstudio.socketio.SocketIOServer;
import com.cowave.hub.admin.domain.notice.entity.bo.NoticeSendBo;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.sender.NoticeChannelSender;
import com.cowave.zoo.framework.helper.socketio.SocketIdentity;
import com.cowave.zoo.framework.helper.socketio.SocketIoHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import static com.cowave.hub.admin.domain.AdminSocketIoNames.EVENT_SERVER_NOTICE_NEW;
import static com.cowave.hub.admin.domain.AdminSocketIoNames.SPACE_NOTICE;

/**
 * @author shanhuiming
 */
@RequiredArgsConstructor
@Component
public class SystemNoticeSender implements NoticeChannelSender {
    private final SocketIoHelper socketIoHelper;
    private final SocketIOServer socketIoServer;

    @Override
    public NoticeChannelType channelType() {
        return NoticeChannelType.SYSTEM;
    }

    @Override
    public void send(NoticeSendBo sendBo) {
        SocketIONamespace namespace = socketIoServer.getNamespace(SPACE_NOTICE);
        if (namespace == null || sendBo.getUserIds().isEmpty()) {
            return;
        }

        Set<Integer> recipients = new HashSet<>(sendBo.getUserIds());
        for (SocketIOClient client : namespace.getAllClients()) {
            SocketIdentity identity = socketIoHelper.identity(client);
            if (identity == null) {
                continue;
            }
            // 系统租户消息按用户推送到所有租户会话，其他租户仅推送到对应会话
            Integer userId = identity.getUserDetails().getUserId();
            if (recipients.contains(userId)
                    && (Objects.equals(sendBo.getTenantId(), 1)
                        || Objects.equals(sendBo.getTenantId(), identity.getUserDetails().getTenantId()))) {
                client.sendEvent(EVENT_SERVER_NOTICE_NEW, sendBo.getTitle());
            }
        }
    }
}
