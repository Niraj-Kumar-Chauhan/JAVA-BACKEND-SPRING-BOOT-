package in.nirajarmy.LibraryManagementSystem.service;

import in.nirajarmy.LibraryManagementSystem.payload.dto.FineDTO;
import in.nirajarmy.LibraryManagementSystem.payload.request.CreateFineRequest;

public interface FineService {

    FineDTO createFine (CreateFineRequest createFineRequest);
}
