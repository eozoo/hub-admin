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
package com.cowave.hub.admin.rpc;

import com.cowave.zoo.http.client.register.HttpClientFactoryBean;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

/**
 * @author shanhuiming
 */
@AutoConfiguration
public class AdminClientAutoConfiguration {

    @Bean
    @ConditionalOnProperty(name = "hub.oauth.url")
    @ConditionalOnMissingBean(AdminOAuthClient.class)
    public HttpClientFactoryBean<AdminOAuthClient> adminOauthClient() {
        HttpClientFactoryBean<AdminOAuthClient> factory = new HttpClientFactoryBean<>();
        factory.setTargetClass(AdminOAuthClient.class);
        return factory;
    }

    @Bean
    @ConditionalOnProperty(name = "hub.admin.url")
    @ConditionalOnMissingBean(AdminMemberClient.class)
    public HttpClientFactoryBean<AdminMemberClient> adminMemberClient() {
        HttpClientFactoryBean<AdminMemberClient> factory = new HttpClientFactoryBean<>();
        factory.setTargetClass(AdminMemberClient.class);
        return factory;
    }
}
