package in.nirajarmy.LibraryManagementSystem.domain;

public enum FineStatus {

    PENDING,

    /* fine has been partially paid */
    PARTIALLY_PAID,

    /* fine has been fully paid */
    PAID,

    /* fine has been waived by an administrator */
    WAIVED
}
