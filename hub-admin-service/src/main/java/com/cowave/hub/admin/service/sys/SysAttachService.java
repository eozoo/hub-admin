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
public interface SysAttachService {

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
