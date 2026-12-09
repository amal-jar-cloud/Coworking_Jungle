package com.smartreservation.common.dto;

import java.io.Serializable;
import java.math.BigDecimal;

/** An amenity. price is an add-on price in TND; zero means included. */
public record AmenityDto(long id, String name, BigDecimal price, String icon) implements Serializable {
}