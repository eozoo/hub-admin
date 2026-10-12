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
package com.cowave.hub.admin.controller.sys;

import com.cowave.zoo.http.client.response.Response;
import com.cowave.zoo.framework.access.annotation.AnonymousGetMapping;
import com.cowave.hub.admin.domain.sys.entity.vo.AttachVo;
import com.cowave.hub.admin.domain.sys.entity.query.AttachQuery;
import com.cowave.hub.admin.domain.sys.entity.command.AttachUpload;
import com.cowave.hub.admin.service.sys.SysAttachService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 附件
 * @order 8
 * @author shanhuiming
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/attach")
public class SysAttachController {

    private final SysAttachService attachService;

    /**
     * 匿名获取图片流
     *
     * @param md5 文件内容md5
     */
    @AnonymousGetMapping("/image/{md5}")
    public void image(HttpServletResponse response, @PathVariable String md5) throws Exception {
        attachService.image(response, md5);
    }

    /**
     * 上传
     *
     * @param file 上传文件
     */
    @PostMapping
    public Response<AttachVo> upload(@NotNull(message = "{admin.attach.empty}") MultipartFile file,
                                     @Validated AttachUpload attachUpload) throws Exception {
        return Response.success(attachService.upload(file, attachUpload));
    }

    /**
     * 下载
     *
     * @param id 附件关联id
     */
    @PreAuthorize("@permits.hasPermit('sys:attach:download')")
    @GetMapping("/{id}")
    public void download(HttpServletResponse response, @PathVariable Long id) throws Exception {
        attachService.download(response, id);
    }

    /**
     * 预览
     *
     * @param id 附件关联id
     */
    @PreAuthorize("@permits.hasPermit('sys:attach:preview')")
    @GetMapping("/preview/{id}")
    public Response<String> preview(@PathVariable Long id) throws Exception {
        return Response.success(attachService.preview(id));
    }

    /**
     * 列表
     *
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @PreAuthorize("@permits.hasPermit('sys:attach:query')")
    @GetMapping
    public Response<Response.Page<AttachVo>> list(AttachQuery query,
                                                  @RequestParam(defaultValue = "1") long pageIndex,
                                                  @RequestParam(defaultValue = "10") long pageSize) throws Exception {
        return Response.page(attachService.list(query, pageIndex, pageSize));
    }

    /**
     * 删除
     *
     * @param ids 附件关联id列表
     */
    @PreAuthorize("@permits.hasPermit('sys:attach:delete')")
    @DeleteMapping("/{ids}")
    public Response<Void> delete(@PathVariable List<Long> ids) throws Exception {
        attachService.delete(ids);
        return Response.success();
    }

    /**
     * 兑换访问地址
     *
     * @param accessKey 访问标识
     */
    @GetMapping("/url/{accessKey}")
    public Response<String> url(@PathVariable String accessKey) throws Exception {
        return Response.success(attachService.url(accessKey));
    }

}
