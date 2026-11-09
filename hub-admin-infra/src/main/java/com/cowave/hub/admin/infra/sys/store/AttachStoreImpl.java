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
package com.cowave.hub.admin.infra.sys.store;

import com.cowave.hub.admin.domain.sys.entity.SysAttach;
import com.cowave.hub.admin.domain.sys.store.AttachStore;
import com.cowave.zoo.framework.helper.minio.MinioHelper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.io.OutputStream;

/**
 * @author shanhuiming
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class AttachStoreImpl implements AttachStore {
    private final MinioHelper minioHelper;

    @Override
    public void image(HttpServletResponse response, SysAttach attach) throws Exception {
        response.setContentType(attach.getContentType());
        response.setHeader("Content-Disposition", "inline");
        try (InputStream in = minioHelper.getInputStream(attach.getBucketName(), attach.getAttachPath());
                OutputStream out = response.getOutputStream()) {
            StreamUtils.copy(in, out);
        }
    }

    @Override
    public void upload(MultipartFile file, SysAttach attach) throws Exception {
        minioHelper.upload(file, attach.getBucketName(), attach.getAttachPath(), true);
    }

    @Override
    public void download(HttpServletResponse response, SysAttach attach) throws Exception {
        minioHelper.download(response, attach.getBucketName(), attach.getAttachPath(), attach.getAttachName());
    }

    @Override
    public void delete(SysAttach attach) {
        Runnable deletion = () -> {
            try {
                minioHelper.delete(attach.getBucketName(), attach.getAttachPath());
            } catch (Exception exception) {
                log.error("Failed to delete unreferenced attachment, attachId={}, bucket={}, path={}",
                        attach.getAttachId(), attach.getBucketName(), attach.getAttachPath(), exception);
            }
        };
        // 文件删除需要等事务提交后再删除
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {deletion.run();
                }
            });
        } else {
            deletion.run();
        }
    }

    @Override
    public String preview(SysAttach attach) throws Exception {
        return minioHelper.preview(attach.getBucketName(), attach.getAttachPath());
    }
}
