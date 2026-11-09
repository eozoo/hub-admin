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
package com.cowave.hub.admin.infra.sys.dao;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.Conflicts;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.ScrollResponse;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.SysOperation;
import com.cowave.hub.admin.domain.sys.entity.bo.OperationScopeBo;
import com.cowave.hub.admin.domain.sys.entity.query.OperationQuery;
import com.cowave.hub.admin.domain.sys.repository.OperationRepository;
import com.cowave.zoo.framework.helper.es.EsHelper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

/**
 * @author shanhuiming
 */
@Repository
@RequiredArgsConstructor
public class OperationDao implements OperationRepository {
    private static final String MAPPING_PROPERTIES = """
            {
                "mappings": {
                    "properties": {
                        "opTime": {
                            "type": "date",
                            "format": "yyyy-MM-dd HH:mm:ss||epoch_millis"
                        }
                    }
                }
            }
            """;

    private final ElasticsearchClient esClient;
    private final EsHelper esHelper;

    @PostConstruct
    public void indexInit() {
        esHelper.indexCreate(SysOperation.INDEX_NAME, MAPPING_PROPERTIES);
        esHelper.indexSetting(SysOperation.INDEX_NAME, 25000);
    }

    @SneakyThrows
    @Override
    public Page<SysOperation> queryList(OperationScopeBo scope, OperationQuery query, long pageIndex, long pageSize) {
        Query filter = operationQuery(scope, query);
        int from = Math.toIntExact(Math.multiplyExact(pageIndex - 1, pageSize));
        int size = Math.toIntExact(pageSize);
        SearchResponse<SysOperation> result = esClient.search(request -> request
                .index(SysOperation.INDEX_NAME).query(filter).from(from).size(size)
                .trackTotalHits(total -> total.enabled(true))
                .source(source -> source.filter(fields -> fields.excludes("request", "response", "opContent")))
                .sort(sort -> sort.field(field -> field.field("opTime").order(SortOrder.Desc))), SysOperation.class);
        List<SysOperation> records = new ArrayList<>();
        for (Hit<SysOperation> hit : result.hits().hits()) {
            if (hit.source() != null) {
                hit.source().setId(hit.id());
                records.add(hit.source());
            }
        }
        long total = result.hits().total() == null ? records.size() : result.hits().total().value();
        return new Page<SysOperation>(pageIndex, pageSize, total).setRecords(records);
    }

    @SneakyThrows
    @Override
    public SysOperation queryById(OperationScopeBo scope, String id) {
        Query filter = accessQuery(scope);
        SearchResponse<SysOperation> result = esClient.search(request -> request
                .index(SysOperation.INDEX_NAME).size(1)
                .query(q -> q.bool(bool -> bool.filter(filter).filter(item -> item.ids(ids -> ids.values(id))))), SysOperation.class);
        if (result.hits().hits().isEmpty()) {
            return null;
        }
        Hit<SysOperation> hit = result.hits().hits().get(0);
        SysOperation operation = hit.source();
        if (operation != null) {
            operation.setId(hit.id());
        }
        return operation;
    }

    @SneakyThrows
    @Override
    public List<SysOperation> queryExportList(OperationScopeBo scope, OperationQuery query) {
        Query filter = operationQuery(scope, query);
        List<SysOperation> records = new ArrayList<>();
        String scrollId = null;
        try {
            // 滚动读取完整结果，避免非分页查询落入ES默认十条或结果窗口上限。
            SearchResponse<SysOperation> result = esClient.search(request -> request
                    .index(SysOperation.INDEX_NAME).query(filter).size(1000).scroll(time -> time.time("1m"))
                    .source(source -> source.filter(fields -> fields.excludes("request", "response", "opContent")))
                    .sort(sort -> sort.field(field -> field.field("opTime").order(SortOrder.Desc))), SysOperation.class);
            scrollId = result.scrollId();
            List<Hit<SysOperation>> hits = result.hits().hits();
            while (!hits.isEmpty()) {
                for (Hit<SysOperation> hit : hits) {
                    if (hit.source() != null) {
                        hit.source().setId(hit.id());
                        records.add(hit.source());
                    }
                }
                String nextScrollId = scrollId;
                ScrollResponse<SysOperation> next = esClient.scroll(request -> request
                        .scrollId(nextScrollId).scroll(time -> time.time("1m")), SysOperation.class);
                scrollId = next.scrollId();
                hits = next.hits().hits();
            }
        } finally {
            if (scrollId != null) {
                String lastScrollId = scrollId;
                esClient.clearScroll(request -> request.scrollId(lastScrollId));
            }
        }
        return records;
    }

    @SneakyThrows
    @Override
    public void delete(OperationScopeBo scope, List<String> ids) {
        if (ids.isEmpty()) {
            return;
        }
        Query filter = accessQuery(scope);
        esClient.deleteByQuery(request -> request.index(SysOperation.INDEX_NAME)
                .query(q -> q.bool(bool -> bool.filter(filter).filter(item -> item.ids(values -> values.values(ids)))))
                .conflicts(Conflicts.Proceed).refresh(true));
    }

    @SneakyThrows
    @Override
    public void clean(OperationScopeBo scope) {
        esClient.deleteByQuery(request -> request.index(SysOperation.INDEX_NAME).query(accessQuery(scope))
                .conflicts(Conflicts.Proceed).refresh(true));
    }

    @SneakyThrows
    @Override
    public void save(SysOperation operation) {
        esClient.index(request -> request.index(SysOperation.INDEX_NAME).document(operation));
    }

    private Query operationQuery(OperationScopeBo scope, OperationQuery query) {
        List<Query> filters = new ArrayList<>();
        filters.add(accessQuery(scope));
        if (StringUtils.isNotBlank(query.getOpModule())) {
            filters.add(Query.of(q -> q.term(term -> term.field("opModule.keyword").value(query.getOpModule()))));
        }
        if (StringUtils.isNotBlank(query.getOpType())) {
            filters.add(Query.of(q -> q.term(term -> term.field("opType.keyword").value(query.getOpType()))));
        }
        if (StringUtils.isNotBlank(query.getOpAction())) {
            filters.add(Query.of(q -> q.term(term -> term.field("opAction.keyword").value(query.getOpAction()))));
        }
        if (query.getOpStatus() != null) {
            filters.add(Query.of(q -> q.term(term -> term.field("opStatus").value(query.getOpStatus().getVal()))));
        }
        if (query.getBeginTime() != null || query.getEndTime() != null) {
            filters.add(Query.of(q -> q.range(range -> range.number(number -> {
                number.field("opTime");
                if (query.getBeginTime() != null) {
                    number.gte((double) query.getBeginTime().getTime());
                }
                if (query.getEndTime() != null) {
                    number.lte((double) query.getEndTime().getTime());
                }
                return number;
            }))));
        }
        if (StringUtils.isNotBlank(query.getOpUser())) {
            String keyword = "*" + query.getOpUser().trim().replace("\\", "\\\\").replace("*", "\\*").replace("?", "\\?") + "*";
            filters.add(Query.of(q -> q.bool(bool -> bool.minimumShouldMatch("1")
                    .should(item -> item.wildcard(wildcard -> wildcard.field("access.accessUserName.keyword").value(keyword)))
                    .should(item -> item.wildcard(wildcard -> wildcard.field("access.accessUserAccount.keyword").value(keyword))))));
        }
        return Query.of(q -> q.bool(bool -> bool.filter(filters)));
    }

    private Query accessQuery(OperationScopeBo scope) {
        if (scope.isDenied()) {
            return Query.of(q -> q.matchNone(none -> none));
        }
        // 所有读写复用同一授权条件，按ID操作也不能越出租户或数据范围。
        List<Query> filters = new ArrayList<>();
        filters.add(Query.of(q -> q.term(term -> term.field("access.accessTenantId").value(scope.getTenantId()))));
        List<Query> ranges = new ArrayList<>();
        if (scope.getUserAccount() != null) {
            ranges.add(Query.of(q -> q.term(term -> term.field("access.accessUserAccount.keyword").value(scope.getUserAccount()))));
        }
        if (scope.getDeptId() != null) {
            ranges.add(Query.of(q -> q.term(term -> term.field("access.accessDeptId").value(scope.getDeptId()))));
        }
        if (!ranges.isEmpty()) {
            filters.add(Query.of(q -> q.bool(bool -> bool.should(ranges).minimumShouldMatch("1"))));
        }
        return Query.of(q -> q.bool(bool -> bool.filter(filters)));
    }
}
