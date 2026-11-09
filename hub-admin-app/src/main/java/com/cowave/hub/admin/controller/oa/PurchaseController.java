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
package com.cowave.hub.admin.controller.oa;

import com.cowave.hub.admin.domain.oa.entity.command.PurchaseCreate;
import com.cowave.hub.admin.domain.oa.entity.command.PurchaseUpdate;
import com.cowave.hub.admin.domain.oa.entity.OAPurchase;
import com.cowave.hub.admin.domain.oa.entity.query.PurchaseQuery;
import com.cowave.hub.admin.service.oa.PurchaseService;
import com.cowave.zoo.http.client.response.Response;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 采购申请
 * @order 35
 * @author shanhuiming
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/flow/purchase")
public class PurchaseController {
    private final PurchaseService purchaseService;

    /**
     * 列表
     */
    @GetMapping
    public Response<Response.Page<OAPurchase>> list(PurchaseQuery query) {
        return Response.page(purchaseService.list(query));
    }

    /**
     * 详情
     *
     * @param id 单据id
     */
    @GetMapping("/{id}")
    public Response<OAPurchase> info(@PathVariable String id) {
        return Response.success(purchaseService.info(id));
    }

    /**
     * 新增
     */
    @PostMapping
    public Response<Void> add(@RequestBody PurchaseCreate purchaseCreate) {
        purchaseService.add(purchaseCreate);
        return Response.success();
    }

    /**
     * 修改
     */
    @PatchMapping
    public Response<Void> update(@RequestBody PurchaseUpdate purchaseUpdate) {
        purchaseService.update(purchaseUpdate);
        return Response.success();
    }

    /**
     * 删除
     *
     * @param ids 单据id集合
     */
    @DeleteMapping("/{ids}")
    public Response<Void> delete(@PathVariable String[] ids) {
        purchaseService.delete(ids);
        return Response.success();
    }
}
