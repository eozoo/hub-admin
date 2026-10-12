package com.cowave.hub.admin.infra.sys.dao;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.sys.entity.SysAttach;
import com.cowave.hub.admin.domain.sys.entity.SysAttachOwner;
import com.cowave.hub.admin.domain.sys.entity.query.AttachQuery;
import com.cowave.hub.admin.domain.sys.entity.pto.AttachPto;
import com.cowave.hub.admin.domain.sys.enums.AttachType;
import com.cowave.hub.admin.domain.sys.repository.SysAttachRepository;
import com.cowave.hub.admin.infra.sys.mapper.SysAttachMapper;
import com.cowave.hub.admin.infra.sys.mapper.SysAttachOwnerMapper;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
@Repository
@RequiredArgsConstructor
public class SysAttachDao extends ServiceImpl<SysAttachMapper, SysAttach> implements SysAttachRepository {
    private final SysAttachOwnerMapper attachOwnerMapper;

    @Override
    public SysAttach queryPublicImageByMd5(String md5) {
        return baseMapper.queryPublicImageByMd5(md5);
    }

    @Override
    public AttachPto queryById(Integer tenantId, Long id) {
        return baseMapper.queryById(tenantId, id);
    }

    @Override
    public List<AttachPto> queryByIds(Integer tenantId, List<Long> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        return baseMapper.queryByIds(tenantId, ids);
    }

    @Override
    public Page<AttachPto> queryList(Integer tenantId, AttachQuery query, long pageIndex, long pageSize) {
        return baseMapper.queryList(new Page<>(pageIndex, pageSize), tenantId, query);
    }

    @Override
    public List<AttachPto> queryByOwner(String ownerId, String ownerModule, AttachType attachType) {
        return baseMapper.queryByOwners(List.of(ownerId), ownerModule, attachType);
    }

    @Override
    public List<AttachPto> queryByOwners(List<String> ownerIds, String ownerModule, AttachType attachType) {
        if (ownerIds.isEmpty()) {
            return List.of();
        }
        return baseMapper.queryByOwners(ownerIds, ownerModule, attachType);
    }

    @Override
    public AttachPto queryLatestByOwner(String ownerId, String ownerModule, AttachType attachType) {
        return baseMapper.queryLatestByOwner(ownerId, ownerModule, attachType);
    }

    @Override
    public SysAttach queryByMd5(Integer tenantId, String md5) {
        return lambdaQuery()
                .eq(SysAttach::getTenantId, tenantId)
                .eq(SysAttach::getMd5, md5)
                .orderByAsc(SysAttach::getAttachId)
                .last("LIMIT 1").one();
    }

    @Override
    public SysAttachOwner queryOwner(Long id) {
        return attachOwnerMapper.selectById(id);
    }

    @Override
    public List<Long> queryOwnerIds(String ownerId, String ownerModule, AttachType attachType) {
        List<SysAttachOwner> owners = attachOwnerMapper.selectList(new LambdaQueryWrapper<SysAttachOwner>()
                .select(SysAttachOwner::getId)
                .eq(SysAttachOwner::getOwnerModule, ownerModule)
                .eq(SysAttachOwner::getOwnerId, ownerId)
                .eq(attachType != null, SysAttachOwner::getAttachType, attachType)
                .orderByDesc(SysAttachOwner::getCreateTime, SysAttachOwner::getId));
        return Collections.copyToList(owners, SysAttachOwner::getId);
    }

    @Override
    public SysAttachOwner queryOwnerByAccessKey(String accessKey) {
        return attachOwnerMapper.selectOne(new LambdaQueryWrapper<SysAttachOwner>()
                .eq(SysAttachOwner::getAccessKey, accessKey));
    }

    @Override
    public void deleteAttachments(Integer tenantId, List<Long> ids, String operator, Date updateTime) {
        if (ids.isEmpty()) {
            return;
        }
        attachOwnerMapper.update(new LambdaUpdateWrapper<SysAttachOwner>()
                .eq(SysAttachOwner::getTenantId, tenantId)
                .in(SysAttachOwner::getId, ids)
                .set(SysAttachOwner::getIsDeleted, 1)
                .set(SysAttachOwner::getUpdateBy, operator)
                .set(SysAttachOwner::getUpdateTime, updateTime));
    }

    @Override
    public void saveOwner(SysAttachOwner owner) {
        attachOwnerMapper.insert(owner);
    }

    @Override
    public boolean updateOwner(SysAttachOwner owner) {
        int updated = attachOwnerMapper.update(new LambdaUpdateWrapper<SysAttachOwner>()
                .eq(SysAttachOwner::getId, owner.getId())
                .eq(SysAttachOwner::getOwnerModule, owner.getOwnerModule())
                .and(wrapper -> wrapper.isNull(SysAttachOwner::getOwnerId).or().eq(SysAttachOwner::getOwnerId, owner.getOwnerId()))
                .set(SysAttachOwner::getOwnerId, owner.getOwnerId())
                .set(SysAttachOwner::getUpdateBy, owner.getUpdateBy())
                .set(SysAttachOwner::getUpdateTime, owner.getUpdateTime()));
        return updated == 1;
    }

    @Override
    public void removeOwners(Integer tenantId, String ownerId, String ownerModule, List<Long> ids) {
        if (ids.isEmpty()) {
            return;
        }
        attachOwnerMapper.removeOwners(tenantId, ownerId, ownerModule, ids);
    }

    @Override
    public List<SysAttach> removeUnreferenced(List<Long> attachIds) {
        return attachIds.isEmpty() ? List.of() : baseMapper.removeUnreferenced(attachIds);
    }

    @Override
    public void clearByOwner(String ownerId, String ownerModule, AttachType attachType, Long id, String operator, Date updateTime) {
        attachOwnerMapper.update(new LambdaUpdateWrapper<SysAttachOwner>()
                .eq(SysAttachOwner::getOwnerModule, ownerModule)
                .eq(SysAttachOwner::getOwnerId, ownerId)
                .eq(attachType != null, SysAttachOwner::getAttachType, attachType)
                .ne(id != null, SysAttachOwner::getId, id)
                .set(SysAttachOwner::getIsDeleted, 1)
                .set(SysAttachOwner::getUpdateBy, operator)
                .set(SysAttachOwner::getUpdateTime, updateTime));
    }

    @Override
    public void deleteOwners(String ownerId, String ownerModule, AttachType attachType, List<Long> ids, String operator, Date updateTime) {
        if (ids.isEmpty()) {
            return;
        }
        attachOwnerMapper.update(new LambdaUpdateWrapper<SysAttachOwner>()
                .eq(SysAttachOwner::getOwnerModule, ownerModule)
                .eq(SysAttachOwner::getOwnerId, ownerId)
                .eq(attachType != null, SysAttachOwner::getAttachType, attachType)
                .in(SysAttachOwner::getId, ids)
                .set(SysAttachOwner::getIsDeleted, 1)
                .set(SysAttachOwner::getUpdateBy, operator)
                .set(SysAttachOwner::getUpdateTime, updateTime));
    }
}
