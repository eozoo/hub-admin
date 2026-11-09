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
package com.cowave.hub.admin.kafka.consumer;

import com.cowave.hub.flow.rpc.proto.entity.notice.FlowNotice;
import com.cowave.hub.flow.rpc.proto.enums.FlowNoticeEventType;
import com.cowave.hub.admin.service.notice.NoticeService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class HubFlowEventConsumer {
    private final ObjectMapper objectMapper;
    private final NoticeService noticeService;

    @KafkaListener(topics = "${hub.kafka.topic.notice}")
    public void consume(ConsumerRecord<?, ?> message) throws JsonProcessingException {
        FlowNotice notice = objectMapper.readValue(String.valueOf(message.value()), FlowNotice.class);
        if (Objects.requireNonNull(notice.eventType()) == FlowNoticeEventType.FLOW_REMINDER) {
            noticeService.receiveFlowReminder(notice);
        } else {
            throw new IllegalArgumentException("Unsupported flow notice event: " + notice.eventType());
        }
    }
}
