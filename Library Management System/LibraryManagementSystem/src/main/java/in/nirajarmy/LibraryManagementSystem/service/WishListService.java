package in.nirajarmy.LibraryManagementSystem.service;

import in.nirajarmy.LibraryManagementSystem.exception.UserException;
import in.nirajarmy.LibraryManagementSystem.payload.dto.WishListDTO;
import in.nirajarmy.LibraryManagementSystem.payload.response.PageResponse;

public interface WishListService {

    WishListDTO addToWishList (Long bookId, String notes)
            throws UserException, Exception;

    void removeFromWishList (Long bookId)
            throws UserException, Exception;

    PageResponse<WishListDTO> getMyWishList (int page, int size)
            throws UserException;
}
