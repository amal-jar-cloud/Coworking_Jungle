package com.smartreservation.api.controller;

import com.smartreservation.api.security.AuthenticatedUser;
import com.smartreservation.client.ResourceClient;
import com.smartreservation.common.dto.AmenityDto;
import com.smartreservation.common.exception.SrmsException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** Amenities are public to read. Linking amenities to a workspace is for administrators. */
@RestController
public class AmenityController {

    private final ResourceClient resources;

    public AmenityController(ResourceClient resources) {
        this.resources = resources;
    }

    @GetMapping("/api/amenities")
    public List<AmenityDto> all() throws SrmsException {
        return resources.listAmenities();
    }

    @GetMapping("/api/resources/{id}/amenities")
    public List<AmenityDto> forResource(@PathVariable long id) throws SrmsException {
        return resources.amenitiesOf(id);
    }

    @PutMapping("/api/resources/{id}/amenities")
    public List<AmenityDto> set(@PathVariable long id,
                                @RequestBody List<Long> amenityIds,
                                HttpServletRequest http) throws SrmsException {
        AuthenticatedUser.from(http).requireAdmin();
        resources.setAmenities(id, amenityIds);
        return resources.amenitiesOf(id);
    }
}