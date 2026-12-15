package in.nirajarmy.LibraryManagementSystem.service;

import in.nirajarmy.LibraryManagementSystem.exception.UserException;
import in.nirajarmy.LibraryManagementSystem.payload.dto.ReservationDTO;
import in.nirajarmy.LibraryManagementSystem.payload.request.ReservationRequest;
import in.nirajarmy.LibraryManagementSystem.payload.request.ReservationSearchRequest;
import in.nirajarmy.LibraryManagementSystem.payload.response.PageResponse;

public interface ReservationService {

    ReservationDTO createReservation(ReservationRequest reservationRequest)
            throws UserException, Exception;

    ReservationDTO createReservationForUser
            (Long userId, ReservationRequest reservationRequest)
            throws Exception, UserException;

    ReservationDTO cancelReservation(Long reservationId)
            throws Exception, UserException;

    ReservationDTO fulFillReservation(Long reservationId)
            throws Exception, UserException;

    PageResponse<ReservationDTO>
    getMyReservations(ReservationSearchRequest searchRequest) throws UserException;

    PageResponse<ReservationDTO>
    searchReservations(ReservationSearchRequest searchRequest);
}
