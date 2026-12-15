package in.nirajarmy.LibraryManagementSystem.domain;

public enum BookLoanType {

    // regular checkout (book loan initiated)
    CHECKOUT,

    // Book renewal (extending due date)
    RENEWAL,

    // Book return (check-in)
    RETURN,
}
