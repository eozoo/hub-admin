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
package com.cowave.hub.admin.schedule;

import com.cowave.hub.job.rpc.JobSchedule;
import com.cowave.hub.job.rpc.proto.enums.BlockStrategy;
import com.cowave.hub.job.rpc.proto.entity.JobExecutionOptions;
import com.cowave.hub.job.rpc.proto.enums.MisfireStrategy;
import com.cowave.hub.job.rpc.proto.entity.command.RegisterScheduleRequest;
import com.cowave.hub.job.rpc.proto.enums.RouteStrategy;
import com.cowave.hub.job.rpc.proto.enums.ScheduleType;
import com.cowave.hub.job.rpc.proto.enums.TaskType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author shanhuiming
 */
@Configuration(proxyBeanMethods = false)
public class OAJobSchedule {

    @Bean
    public JobSchedule leaveSubmissionSchedule() {
        return newSchedule("leave", "请假流程同步", "syncLeaveSubmissions", "leaveServiceImpl.syncProcesses()");
    }

    @Bean
    public JobSchedule meetingApplicationSchedule() {
        return newSchedule("meeting", "会议流程同步", "syncMeetingApplications", "meetingServiceImpl.syncProcesses()");
    }

    @Bean
    public JobSchedule purchaseApplicationSchedule() {
        return newSchedule("purchase", "采购流程同步", "syncPurchaseApplications", "purchaseServiceImpl.syncProcesses()");
    }

    private JobSchedule newSchedule(String business, String name, String handlerName, String method) {
        RegisterScheduleRequest request = RegisterScheduleRequest.newBuilder()
                .setJobKey("flow:" + business + ":sync")
                .setTaskName(name)
                .setHandlerName(handlerName)
                .setScheduleType(ScheduleType.FIX_RATE)
                .setScheduleParam("5")
                .setMisfireStrategy(MisfireStrategy.FIRE_NOW)
                .setExecution(JobExecutionOptions.newBuilder()
                        .setTaskType(TaskType.BEAN)
                        .setTimeoutSeconds(120)
                        .setRouteStrategy(RouteStrategy.FIRST)
                        .setBlockStrategy(BlockStrategy.DISCARD_LATER))
                .build();
        return new JobSchedule(handlerName, method, request);
    }
}
