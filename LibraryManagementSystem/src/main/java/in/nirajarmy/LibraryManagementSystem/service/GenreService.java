package in.nirajarmy.LibraryManagementSystem.service;

import in.nirajarmy.LibraryManagementSystem.exception.GenreException;
import in.nirajarmy.LibraryManagementSystem.model.Genre;
import in.nirajarmy.LibraryManagementSystem.payload.dto.GenreDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface GenreService {

    GenreDTO createGenre (GenreDTO genreDTO);

    List<GenreDTO> getAllGenres();

    GenreDTO getGenreById (Long genreId) throws GenreException;

    GenreDTO updateGenre (Long genreId, GenreDTO genreDTO) throws GenreException;

    void deleteGenre (Long genreId) throws GenreException;

    void hardDeleteGenre (Long genreId) throws GenreException;

    List<GenreDTO> getAllActiveGenreWithSubGenres ();

    List<GenreDTO> getTopLevelGenre ();

//    Page<GenreDTO> searchGenres (String searchTerm, Pageable pageable);

    long getTotalActiveGenres ();

    long getBookCountByGenreId ( Long genreId );
}
