package in.nirajarmy.LibraryManagementSystem.service.Impl;

import in.nirajarmy.LibraryManagementSystem.exception.UserException;
import in.nirajarmy.LibraryManagementSystem.mapper.WishListMapper;
import in.nirajarmy.LibraryManagementSystem.model.Book;
import in.nirajarmy.LibraryManagementSystem.model.User;
import in.nirajarmy.LibraryManagementSystem.model.WishList;
import in.nirajarmy.LibraryManagementSystem.payload.dto.WishListDTO;
import in.nirajarmy.LibraryManagementSystem.payload.response.PageResponse;
import in.nirajarmy.LibraryManagementSystem.repository.BookRepository;
import in.nirajarmy.LibraryManagementSystem.repository.WishListRepository;
import in.nirajarmy.LibraryManagementSystem.service.UserService;
import in.nirajarmy.LibraryManagementSystem.service.WishListService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class WishListServiceImpl implements WishListService {

    private final WishListRepository wishListRepository;

    private final UserService userService;

    private final BookRepository bookRepository;

    private final WishListMapper wishListMapper;

    @Override
    public WishListDTO addToWishList(Long bookId, String notes)
            throws UserException, Exception {

        User user = userService.getCurrentUser();

//        1. validate book exist
        Book book = bookRepository.findById(bookId)
                .orElseThrow(
                        () -> new Exception("book not found")
                );

//        2. check if book is already in wishList
        if (wishListRepository.existsByUserIdAndBookId(user.getId(), bookId)) {

            throw new Exception("book is already in your wishList");
        }

//        3. create wishList
        WishList wishList = new WishList();
        wishList.setUser(user);
        wishList.setBook(book);
        wishList.setNotes(notes);

        WishList savedWishList = wishListRepository.save(wishList);

        return wishListMapper.toDTO(savedWishList);
    }

    @Override
    public void removeFromWishList(Long bookId) throws UserException, Exception {

        User user = userService.getCurrentUser();

        WishList wishList = wishListRepository.findByUserIdAndBookId(user.getId(), bookId);

        if (wishList == null) {

            throw new Exception("book is not in your wishList");
        }

        wishListRepository.delete(wishList);
    }

    @Override
    public PageResponse<WishListDTO> getMyWishList(int page, int size)
            throws UserException {

        Long userId  = userService.getCurrentUser().getId();

        Pageable pageable = PageRequest
                .of(page, size, Sort.by("addedAt").descending());

        Page<WishList> wishListPage = wishListRepository.findByUserId(userId, pageable);

        return convertToPageResponse(wishListPage);
    }


    private PageResponse<WishListDTO> convertToPageResponse(Page<WishList> wishListPage) {

        List<WishListDTO> wishListDTOS = wishListPage.getContent()
                .stream()
                .map(wishListMapper::toDTO)
                .collect(Collectors.toList());

        return new PageResponse<>(
                wishListDTOS,
                wishListPage.getNumber(),
                wishListPage.getSize(),
                wishListPage.getTotalElements(),
                wishListPage.getTotalPages(),
                wishListPage.isLast(),
                wishListPage.isFirst(),
                wishListPage.isEmpty()
        );
    }
}
