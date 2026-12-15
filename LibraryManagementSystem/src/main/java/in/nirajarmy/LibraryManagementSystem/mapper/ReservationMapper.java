package in.nirajarmy.LibraryManagementSystem.mapper;


import in.nirajarmy.LibraryManagementSystem.model.Reservation;
import in.nirajarmy.LibraryManagementSystem.payload.dto.ReservationDTO;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;

@Component
public class ReservationMapper {

    public ReservationDTO toDTO (Reservation reservation) {

        if (reservation == null) {

            return null;
        }

        ReservationDTO reservationDTO = new ReservationDTO();
        reservationDTO.setId(reservation.getId());

        // user information
        if (reservation.getUser() != null) {

            reservationDTO.setUserId(reservation.getUser().getId());
            reservationDTO.setUserName(reservation.getUser().getFullName());
            reservationDTO.setUserEmail(reservation.getUser().getEmail());
        }


        // Book information
        if (reservation.getBook() != null) {

            reservationDTO.setBookId(reservation.getBook().getId());
            reservationDTO.setBookTitle(reservation.getBook().getTitle());
            reservationDTO.setBookIsbn(reservation.getBook().getIsbn());
            reservationDTO.setBookAuthor(reservation.getBook().getAuthor());
            reservationDTO.setIsBookAvailable
                    (reservation.getBook().getAvailableCopies() > 0);

        }


        // Reservation details
        reservationDTO.setStatus(reservation.getStatus());
        reservationDTO.setReservedAt(reservation.getReservedAt());
        reservationDTO.setAvailableAt(reservation.getAvailableAt());
        reservationDTO.setAvailableUntil(reservation.getAvailableUntil());
        reservationDTO.setFulfilledAt(reservation.getFulfilledAt());
        reservationDTO.setCancelledAt(reservation.getCancelledAt());
        reservationDTO.setQueuePosition(reservation.getQueuePosition());
        reservationDTO.setNotificationSent(reservation.getNotificationSent());
        reservationDTO.setNotes(reservation.getNotes());
        reservationDTO.setCreatedAt(reservation.getCreatedAt());
        reservationDTO.setUpdatedAt(reservation.getUpdatedAt());


        // Computed fields
        reservationDTO.setExpired(reservation.hasExpired());
        reservationDTO.setCanBeCancelled(reservation.getCanBeCancelled());


        // Calculate hours until expiry
        if (reservation.getAvailableUntil() != null) {
            LocalDateTime now = LocalDateTime.now();

            if (now.isBefore(reservation.getAvailableUntil())) {
                long hours = Duration.between(now, reservation.getAvailableUntil()).toHours();

                reservationDTO.setHoursUntilExpiry(hours);
            }else {

                reservationDTO.setHoursUntilExpiry(0L);
            }
        }

        return reservationDTO;
    }
}
