package com.smartreservation.common.rmi;

import com.smartreservation.common.dto.AmenityDto;
import com.smartreservation.common.dto.ResourceDto;
import com.smartreservation.common.dto.ResourceSearchCriteria;
import com.smartreservation.common.dto.ResourceUpsertCommand;
import com.smartreservation.common.enums.ResourceStatus;
import com.smartreservation.common.exception.SrmsException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface ResourceRemoteService extends Remote {

    List<ResourceDto> search(ResourceSearchCriteria criteria) throws RemoteException;

    ResourceDto getById(long resourceId) throws RemoteException, SrmsException;

    ResourceDto create(ResourceUpsertCommand command) throws RemoteException, SrmsException;

    ResourceDto update(long resourceId, ResourceUpsertCommand command) throws RemoteException, SrmsException;

    void delete(long resourceId) throws RemoteException, SrmsException;

    ResourceDto setStatus(long resourceId, ResourceStatus status) throws RemoteException, SrmsException;

    /** Every amenity offered by the platform. */
    List<AmenityDto> listAmenities() throws RemoteException;

    /** The amenities linked to one workspace. */
    List<AmenityDto> amenitiesOf(long resourceId) throws RemoteException, SrmsException;

    /** Replaces the amenities of one workspace with the given ids. */
    void setAmenities(long resourceId, List<Long> amenityIds) throws RemoteException, SrmsException;
}