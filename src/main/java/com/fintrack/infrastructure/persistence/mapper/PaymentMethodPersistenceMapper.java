package com.fintrack.infrastructure.persistence.mapper;

import com.fintrack.domain.model.PaymentMethod;
import com.fintrack.infrastructure.persistence.entity.PaymentMethodEntity;
import org.springframework.stereotype.Component;

@Component
public class PaymentMethodPersistenceMapper {

    public PaymentMethod toDomain(PaymentMethodEntity entity) {
        if (entity == null) return null;
        PaymentMethod pm = new PaymentMethod();
        pm.setId(entity.getId());
        pm.setUserId(entity.getUserId());
        pm.setName(entity.getName());
        pm.setType(PaymentMethod.PaymentType.valueOf(entity.getType().name()));
        pm.setActive(entity.isActive());
        pm.setCreatedAt(entity.getCreatedAt());
        return pm;
    }

    public PaymentMethodEntity toEntity(PaymentMethod pm) {
        if (pm == null) return null;
        PaymentMethodEntity entity = new PaymentMethodEntity();
        entity.setId(pm.getId());
        entity.setUserId(pm.getUserId());
        entity.setName(pm.getName());
        entity.setType(PaymentMethodEntity.Type.valueOf(pm.getType().name()));
        entity.setActive(pm.isActive());
        return entity;
    }
}