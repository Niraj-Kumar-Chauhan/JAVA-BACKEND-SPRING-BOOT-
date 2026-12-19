package in.nirajarmy.LibraryManagementSystem.mapper;


import in.nirajarmy.LibraryManagementSystem.model.WishList;
import in.nirajarmy.LibraryManagementSystem.payload.dto.WishListDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class WishListMapper {

    private final BookMapper bookMapper;

    public WishListDTO toDTO (WishList wishList) {

        if (wishList == null) {

            return null;
        }

        WishListDTO wishListDTO = new WishListDTO();

        wishListDTO.setId(wishList.getId());

        if (wishList.getUser() != null) {

            wishListDTO.setUserId(wishList.getUser().getId());
            wishListDTO.setUserFullName(wishList.getUser().getFullName());
        }

        if (wishList.getBook() != null) {

            wishListDTO.setBook(bookMapper.toDTO(wishList.getBook()));
        }

        wishListDTO.setAddedAt(LocalDateTime.now());
        wishListDTO.setNotes(wishList.getNotes());

        return wishListDTO;
    }
}
