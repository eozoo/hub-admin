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
package com.cowave.hub.admin.domain.sys.store;

import com.cowave.hub.admin.domain.sys.entity.SysAttach;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author shanhuiming
 */
public interface AttachStore {

    /**
     * 获取图片流
     */
    void image(HttpServletResponse response, SysAttach attach) throws Exception;

    /**
     * 上传
     */
    void upload(MultipartFile file, SysAttach attach) throws Exception;

    /**
     * 下载
     */
    void download(HttpServletResponse response, SysAttach attach) throws Exception;

    /**
     * 删除
     */
    void delete(SysAttach attach);

    /**
     * 预览
     */
    String preview(SysAttach attach) throws Exception;
}
