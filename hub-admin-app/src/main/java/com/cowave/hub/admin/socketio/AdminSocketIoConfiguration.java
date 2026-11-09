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
package com.cowave.hub.admin.socketio;

import com.cowave.zoo.framework.helper.socketio.SocketIoHelper;
import com.cowave.hub.admin.socketio.event.GetNoticeCountEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

import static com.cowave.hub.admin.domain.AdminSocketIoNames.EVENT_CLIENT_NOTICE_COUNT;
import static com.cowave.hub.admin.domain.AdminSocketIoNames.SPACE_NOTICE;

/**
 * @author shanhuiming
 */
@RequiredArgsConstructor
@Configuration
public class AdminSocketIoConfiguration {
    private final SocketIoHelper socketIoHelper;
    private final GetNoticeCountEvent getNoticeCountEvent;

    @PostConstruct
    public void init() {
        socketIoHelper.registerConnectListener(SPACE_NOTICE);
        socketIoHelper.registerDisconnectListener(SPACE_NOTICE);
        socketIoHelper.registerDataListener(SPACE_NOTICE, EVENT_CLIENT_NOTICE_COUNT, Object.class, getNoticeCountEvent);
    }
}
