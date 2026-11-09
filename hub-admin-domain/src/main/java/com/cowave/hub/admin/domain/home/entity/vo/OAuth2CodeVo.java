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
package com.cowave.hub.admin.domain.home.entity.vo;

import java.util.List;

/**
 * 授权码及其对应的应用信息
 *
 * @param code 授权码
 * @param clientName 应用名称
 * @param authScope 授权范围
 * @author shanhuiming
 */
public record OAuth2CodeVo(String code, String clientName, List<String> authScope) {

}
