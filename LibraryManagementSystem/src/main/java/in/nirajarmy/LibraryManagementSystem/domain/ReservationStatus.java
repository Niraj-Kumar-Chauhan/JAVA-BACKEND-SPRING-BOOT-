package in.nirajarmy.LibraryManagementSystem.domain;

public enum ReservationStatus {

    /* Reservation is active and waiting for book to become available */
    PENDING,

    /* Book is now available and user has been notified */
    AVAILABLE,

    /* user has checked out the reserved book */
    FULFILLED,

    /* user has canceled reservation */
    CANCELED
}
