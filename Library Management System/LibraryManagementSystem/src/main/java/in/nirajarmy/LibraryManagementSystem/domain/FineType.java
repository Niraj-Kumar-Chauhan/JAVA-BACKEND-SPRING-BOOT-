package in.nirajarmy.LibraryManagementSystem.domain;

public enum FineType {

    OVERDUE,

    /* fine for damaged books */
    DAMAGE,

    /* fine for lost book (replacement cost) */
    LOSS,

    /* processing or administrative fees */
    PROCESSING
}
