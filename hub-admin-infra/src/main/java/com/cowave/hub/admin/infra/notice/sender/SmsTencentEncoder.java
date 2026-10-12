package com.cowave.hub.admin.infra.notice.sender;

import com.cowave.zoo.http.client.invoke.codec.HttpEncoder;
import com.cowave.zoo.http.client.request.HttpRequest;

/**
 * @author shanhuiming
 */
public class SmsTencentEncoder implements HttpEncoder {

    @Override
    public void encode(HttpRequest request, Object body) {
        // TC3签名基于序列化后的正文，发送时必须保留完全相同的字节
        request.body((String) body);
    }
}
