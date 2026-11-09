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

import com.cowave.hub.admin.domain.sys.enums.DetailFieldType;
import com.cowave.hub.admin.domain.sys.enums.DetailTagTone;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 只读详情的声明式布局，不包含表达式或脚本。
 *
 * @author shanhuiming
 */
@Getter
@Setter
public class DetailSchema {

    /**
     * 模板配置版本
     */
    @NotNull(message = "{admin.alarm.template.schema.invalid}")
    @Min(1)
    @Max(1)
    private Integer version = 1;

    /**
     * 展示分组
     */
    @Valid
    @NotEmpty(message = "{admin.alarm.template.schema.invalid}")
    @Size(max = 20)
    private List<@NotNull(message = "{admin.alarm.template.schema.invalid}") Section> sections;

    /**
     * 展示分组
     */
    @Getter
    @Setter
    public static class Section {

        /**
         * 分组标题
         */
        @Size(max = 80)
        private String title;

        /**
         * 分组列数
         */
        @NotNull(message = "{admin.alarm.template.schema.invalid}")
        @Min(1)
        @Max(3)
        private Integer columns = 2;

        /**
         * 是否允许折叠分组
         */
        private boolean collapsible;

        /**
         * 分组中的展示字段
         */
        @Valid
        @NotEmpty(message = "{admin.alarm.template.schema.invalid}")
        @Size(max = 100)
        private List<@NotNull(message = "{admin.alarm.template.schema.invalid}") Field> fields;
    }

    /**
     * 只读字段
     */
    @Getter
    @Setter
    public static class Field {

        /**
         * 展示名称
         */
        @NotBlank(message = "{admin.alarm.template.schema.invalid}")
        @Size(max = 80)
        private String label;

        /**
         * 字段取值路径
         */
        @NotBlank(message = "{admin.alarm.template.schema.invalid}")
        @Size(max = 256)
        @Pattern(regexp = "[a-zA-Z_][a-zA-Z0-9_]*(\\.[a-zA-Z0-9_]+)*",
                message = "{admin.alarm.template.schema.invalid}")
        private String path;

        /**
         * 字段展示类型
         */
        @NotNull(message = "{admin.alarm.template.schema.invalid}")
        private DetailFieldType type = DetailFieldType.TEXT;

        /**
         * 字段占用列数
         */
        @NotNull(message = "{admin.alarm.template.schema.invalid}")
        @Min(1)
        @Max(3)
        private Integer span = 1;

        /**
         * 空值占位文本
         */
        @Size(max = 80)
        private String emptyText = "-";

        /**
         * 枚举值展示映射
         */
        @Valid
        @Size(max = 50)
        private List<@NotNull(message = "{admin.alarm.template.schema.invalid}") Mapping> mappings;
    }

    /**
     * 枚举值的展示映射
     */
    @Getter
    @Setter
    public static class Mapping {

        /**
         * 原始枚举值
         */
        @NotNull(message = "{admin.alarm.template.schema.invalid}")
        @Size(max = 128)
        private String value;

        /**
         * 展示名称
         */
        @NotBlank(message = "{admin.alarm.template.schema.invalid}")
        @Size(max = 80)
        private String label;

        /**
         * 标签色调
         */
        @NotNull(message = "{admin.alarm.template.schema.invalid}")
        private DetailTagTone tone = DetailTagTone.INFO;
    }
}

