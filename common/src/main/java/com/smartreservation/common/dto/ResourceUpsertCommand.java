package com.smartreservation.common.dto;

import com.smartreservation.common.enums.ResourceStatus;
import com.smartreservation.common.enums.ResourceType;
import java.io.Serializable;
import java.math.BigDecimal;

public record ResourceUpsertCommand(
        String name,
        ResourceType type,
        String description,
        String location,
        int capacity,
        ResourceStatus status,
        BigDecimal pricePerHour) implements Serializable {
}