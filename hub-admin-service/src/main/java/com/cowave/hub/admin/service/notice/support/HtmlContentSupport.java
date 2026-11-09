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
package com.cowave.hub.admin.service.notice.support;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * @author shanhuiming
 */
@Component
public class HtmlContentSupport {

    /**
     * 清理编辑器富文本
     */
    public String cleanRichText(String content) {
        if (content == null) {
            return null;
        }
        // 正文只保留编辑器支持的标签与属性，媒体关联从清理后的正文解析
        Safelist safelist = Safelist.relaxed().addTags("video", "s", "span", "sub", "sup")
                .addAttributes("img", "data-owner-id", "data-file-name")
                .addAttributes("video", "data-owner-id", "data-file-name", "src", "controls", "preload")
                .addAttributes(":all", "style")
                .addProtocols("video", "src", "http", "https")
                .addEnforcedAttribute("a", "rel", "noopener noreferrer nofollow");
        // 保留站内公开图片的相对路径，同时沿用协议白名单。
        String html = Jsoup.clean(content, "https://localhost/", safelist.preserveRelativeLinks(true),
                new Document.OutputSettings());
        // CSS只接受字体、颜色、对齐和缩进的简单值，不允许URL或表达式
        Document document = Jsoup.parseBodyFragment(html);
        document.outputSettings().prettyPrint(false);
        // 受宿主保护的媒体不接受直链，展示时只按真实关联兑换地址。
        for (Element media : document.select("img[data-owner-id], video[data-owner-id]")) {
            media.removeAttr("src");
        }
        for (Element element : document.select("[style]")) {
            StringBuilder safeStyle = new StringBuilder();
            for (String declaration : element.attr("style").split(";")) {
                String[] pair = declaration.split(":", 2);
                if (pair.length != 2) {
                    continue;
                }
                String key = pair[0].trim().toLowerCase(Locale.ROOT);
                String value = pair[1].trim();
                boolean allowed = switch (key) {
                    case "text-align" -> value.matches("left|right|center|justify");
                    case "font-size", "margin-left" -> value.matches("[0-9]{1,3}(px|pt)");
                    case "font-family" -> value.matches("[a-zA-Z0-9 ,'\"-]{1,100}");
                    case "color", "background-color" -> value.matches("#[a-fA-F0-9]{3,8}|[a-zA-Z]{1,20}|rgba?\\([0-9.,% ]+\\)");
                    default -> false;
                };
                if (allowed) {
                    safeStyle.append(key).append(':').append(value).append(';');
                }
            }
            if (safeStyle.isEmpty()) {
                element.removeAttr("style");
            } else {
                element.attr("style", safeStyle.toString());
            }
        }
        return document.body().html();
    }

    /**
     * 是否包含文字或媒体内容
     */
    public boolean hasContent(String content) {
        if (content == null) {
            return false;
        }
        Document document = Jsoup.parseBodyFragment(content);
        return !document.text().isBlank()
                || !document.select("img[data-owner-id], video[data-owner-id], img[src], video[src]").isEmpty();
    }

    /**
     * 解析媒体中的附件关联id
     *
     * @throws IllegalArgumentException 关联id格式不正确
     */
    public Set<Long> extractOwnerIds(String content) {
        Set<Long> ids = new LinkedHashSet<>();
        if (content == null) {
            return ids;
        }
        for (Element media : Jsoup.parseBodyFragment(content).select("img[data-owner-id], video[data-owner-id]")) {
            String value = media.attr("data-owner-id");
            if (!value.matches("[1-9][0-9]*")) {
                throw new IllegalArgumentException("Invalid media owner ID");
            }
            ids.add(Long.valueOf(value));
        }
        return ids;
    }

    /**
     * 按实际附件关联回填访问标识
     */
    public String fillAccessKeys(String content, Map<String, String> keys) {
        if (content == null || !content.contains("data-owner-id")) {
            return content;
        }
        // 标识只能由调用方根据真实附件关联提供。
        Document document = Jsoup.parseBodyFragment(content);
        document.outputSettings().prettyPrint(false);
        for (Element media : document.select("img[data-owner-id], video[data-owner-id]")) {
            media.removeAttr("src");
            String key = keys.get(media.attr("data-owner-id"));
            if (key == null) {
                media.removeAttr("data-access-key");
            } else {
                media.attr("data-access-key", key);
            }
        }
        return document.body().html();
    }
}
