package in.nirajarmy.LibraryManagementSystem.controller;


import in.nirajarmy.LibraryManagementSystem.exception.UserException;
import in.nirajarmy.LibraryManagementSystem.payload.dto.WishListDTO;
import in.nirajarmy.LibraryManagementSystem.payload.response.ApiResponse;
import in.nirajarmy.LibraryManagementSystem.payload.response.PageResponse;
import in.nirajarmy.LibraryManagementSystem.service.WishListService;
import lombok.RequiredArgsConstructor;
import org.json.HTTP;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/wishList")
public class WishListController {

    private final WishListService wishListService;

    @PostMapping("/add/{bookId}")
    public ResponseEntity<?> addToWishList
            (
                    @PathVariable Long bookId,
                    @RequestParam(required = false) String notes
            ) throws UserException, Exception {
        

        WishListDTO wishListDTO = wishListService.addToWishList(bookId, notes);

        return ResponseEntity.ok(wishListDTO);
    }

    @DeleteMapping("/remove/{bookId}")
    public ResponseEntity<ApiResponse> removeFromWishList
            (@PathVariable Long bookId) throws UserException, Exception {

        wishListService.removeFromWishList(bookId);

        return ResponseEntity.ok(
                new ApiResponse
                        (
                                "book removed from wishList Successfully",
                                true
                        )
        );
    }

    @GetMapping("/my-wishList")
    public ResponseEntity<PageResponse<WishListDTO>> getMyWishList (

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) throws UserException {

        PageResponse<WishListDTO> pageResponse
                = wishListService.getMyWishList(page, size);

        return ResponseEntity.ok(pageResponse);

    }
}
