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
package com.cowave.hub.admin.service.sys;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.command.AttachUpload;
import com.cowave.hub.admin.domain.sys.entity.query.AttachQuery;
import com.cowave.hub.admin.domain.sys.entity.vo.AttachVo;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface AttachService {

    /**
     * 匿名获取图片流
     */
    void image(HttpServletResponse response, String md5) throws Exception;

    /**
     * 上传
     */
    AttachVo upload(MultipartFile file, AttachUpload attachUpload) throws Exception;

    /**
     * 下载
     */
    void download(HttpServletResponse response, Long id) throws Exception;

    /**
     * 预览
     */
    String preview(Long id) throws Exception;

    /**
     * 列表
     */
    Page<AttachVo> list(AttachQuery query, long pageIndex, long pageSize);

    /**
     * 删除
     */
    void delete(List<Long> ids);

    /**
     * 兑换访问地址
     */
    String url(String accessKey) throws Exception;

}
