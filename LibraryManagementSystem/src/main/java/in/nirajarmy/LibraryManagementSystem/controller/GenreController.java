package in.nirajarmy.LibraryManagementSystem.controller;


import in.nirajarmy.LibraryManagementSystem.exception.GenreException;
import in.nirajarmy.LibraryManagementSystem.model.Genre;
import in.nirajarmy.LibraryManagementSystem.payload.dto.GenreDTO;
import in.nirajarmy.LibraryManagementSystem.payload.response.ApiResponse;
import in.nirajarmy.LibraryManagementSystem.service.GenreService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/genres")
public class GenreController {

    private final GenreService genreService;


    @PostMapping("/create")
    public ResponseEntity<GenreDTO> addGenre (@RequestBody GenreDTO genreDTO) {

        GenreDTO createdGenre = genreService.createGenre(genreDTO);

        return ResponseEntity.ok(createdGenre);

    }

    @GetMapping
    public ResponseEntity<?> getAllGenres () {

        List<GenreDTO> genres = genreService.getAllGenres();

        return ResponseEntity.ok(genres);

    }


    @GetMapping("/{genreId}")
    public ResponseEntity<?> getGenreById (
            @PathVariable("genreId") Long genreId
    ) throws GenreException {

        GenreDTO genreDTO = genreService.getGenreById(genreId);

        return ResponseEntity.ok(genreDTO);

    }

    @PutMapping("/{genreId}")
    public ResponseEntity<?> updateGenre (
            @PathVariable("genreId") Long genreId,
            @RequestBody GenreDTO genreDTO
    ) throws GenreException {

        GenreDTO genreDTORes = genreService.updateGenre(genreId, genreDTO);

        return ResponseEntity.ok(genreDTORes);

    }


    @DeleteMapping("/{genreId}/soft-delete")
    public ResponseEntity<?> deleteGenre (
            @PathVariable("genreId") Long genreId
    ) throws GenreException {

        genreService.deleteGenre(genreId);

        ApiResponse response =
                new ApiResponse("genre deleted -> soft delete", true);

        return ResponseEntity.ok(response);

    }

    @DeleteMapping("/{genreId}/hard-delete")
    public ResponseEntity<?> hardDeleteGenre (
            @PathVariable("genreId") Long genreId
            ) throws GenreException {

        genreService.hardDeleteGenre(genreId);

        ApiResponse response =
                new ApiResponse("genre deleted -> hard delete", true);

        return ResponseEntity.ok(response);

    }


    @GetMapping("/top-level")
    public ResponseEntity<?> getTopLevelGenres () {

        List<GenreDTO> genreDTOS = genreService.getTopLevelGenre();

        return ResponseEntity.ok(genreDTOS);
    }

    @GetMapping("/count-active-genres")
    public ResponseEntity<?> getTotalActiveGenres () {

        long totalActiveGenres = genreService.getTotalActiveGenres();

        return ResponseEntity.ok(totalActiveGenres);
    }

    @GetMapping("/{genreId}/book-count")
    public ResponseEntity<?> getBookCountByGenre (@PathVariable Long genreId) {

        long count = genreService.getBookCountByGenreId(genreId);

        return ResponseEntity.ok(count);
    }
}
