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
package com.cowave.hub.admin.domain.rbac.entity.command;

import com.cowave.hub.admin.domain.rbac.entity.SysPost;
import com.cowave.zoo.tools.Converts;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class PostCreate {

    /**
     * 岗位名称
     */
    @NotBlank(message = "{admin.post.name.null}")
    @Size(max = 64)
    private String postName;

    /**
     * 租户内唯一的岗位编码
     */
    @NotBlank(message = "{admin.post.code.null}")
    @Size(max = 64)
    private String postCode;

    /**
     * 上级岗位id，0表示根节点
     */
    @NotNull(message = "{admin.post.parent.null}")
    @Min(0)
    private Integer parentId = 0;

    /**
     * 岗位级别
     */
    @NotNull(message = "{admin.post.level.null}")
    @Min(0)
    @Max(32767)
    private Integer postLevel = 1;

    /**
     * 岗位类型编码
     */
    @Size(max = 64)
    private String postType;

    /**
     * 备注
     */
    @Size(max = 200)
    private String remark;

    public SysPost newPost() {
        SysPost post = Converts.copyProperties(this, SysPost.class);
        post.setPostName(postName.trim());
        post.setPostCode(postCode.trim());
        return post;
    }
}
