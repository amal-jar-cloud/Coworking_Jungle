package com.smartreservation.common.dto;

import com.smartreservation.common.enums.ResourceStatus;
import com.smartreservation.common.enums.ResourceType;
import java.io.Serializable;
import java.math.BigDecimal;

/** pricePerHour is in Tunisian dinars (TND). */
public record ResourceDto(
        long id,
        String name,
        ResourceType type,
        String description,
        String location,
        int capacity,
        ResourceStatus status,
        BigDecimal pricePerHour) implements Serializable {
}