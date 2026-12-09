package com.smartreservation.server.rmi;

import com.smartreservation.common.dto.AmenityDto;
import com.smartreservation.common.dto.ResourceDto;
import com.smartreservation.common.dto.ResourceSearchCriteria;
import com.smartreservation.common.dto.ResourceUpsertCommand;
import com.smartreservation.common.enums.ResourceStatus;
import com.smartreservation.common.exception.SrmsException;
import com.smartreservation.common.rmi.ResourceRemoteService;
import com.smartreservation.server.service.AmenityService;
import com.smartreservation.server.service.ResourceService;
import java.rmi.RemoteException;
import java.util.List;

/** Thin RMI adapter. Stateless, so it is safe for concurrent RMI calls. */
public class ResourceRemoteServiceImpl implements ResourceRemoteService {

    private final ResourceService resources = new ResourceService();
    private final AmenityService amenities = new AmenityService();

    @Override
    public List<ResourceDto> search(ResourceSearchCriteria criteria) throws RemoteException {
        try {
            return resources.search(criteria);
        } catch (SrmsException e) {
            throw new RemoteException(e.getMessage(), e);
        }
    }

    @Override
    public ResourceDto getById(long resourceId) throws SrmsException {
        return resources.getById(resourceId);
    }

    @Override
    public ResourceDto create(ResourceUpsertCommand command) throws SrmsException {
        return resources.create(command);
    }

    @Override
    public ResourceDto update(long resourceId, ResourceUpsertCommand command) throws SrmsException {
        return resources.update(resourceId, command);
    }

    @Override
    public void delete(long resourceId) throws SrmsException {
        resources.delete(resourceId);
    }

    @Override
    public ResourceDto setStatus(long resourceId, ResourceStatus status) throws SrmsException {
        return resources.setStatus(resourceId, status);
    }

    @Override
    public List<AmenityDto> listAmenities() throws RemoteException {
        try {
            return amenities.list();
        } catch (SrmsException e) {
            throw new RemoteException(e.getMessage(), e);
        }
    }

    @Override
    public List<AmenityDto> amenitiesOf(long resourceId) throws SrmsException {
        return amenities.forResource(resourceId);
    }

    @Override
    public void setAmenities(long resourceId, List<Long> amenityIds) throws SrmsException {
        amenities.setForResource(resourceId, amenityIds);
    }
}