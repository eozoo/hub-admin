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
package com.cowave.hub.admin.infra.oa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cowave.hub.admin.domain.oa.entity.OAPurchase;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author shanhuiming
 */
@Mapper
public interface PurchaseMapper extends BaseMapper<OAPurchase> {

    /**
     * 领取待同步单据
     */
    @Select(value = """
            with pending as (
                select purchase_id from oa_purchase
                where process_status in (1, 6) and next_claim_time <= statement_timestamp()
                order by next_claim_time, purchase_id
                limit 20 for update skip locked
            )
            update oa_purchase a set next_claim_time = date_trunc('milliseconds', statement_timestamp()) + interval '30 seconds'
            from pending p where a.purchase_id = p.purchase_id
            returning a.*
            """, affectData = true)
    @Options(useCache = false, flushCache = Options.FlushCachePolicy.TRUE)
    @ResultMap("mybatis-plus_OAPurchase")
    List<OAPurchase> claimPendingProcesses();
}
