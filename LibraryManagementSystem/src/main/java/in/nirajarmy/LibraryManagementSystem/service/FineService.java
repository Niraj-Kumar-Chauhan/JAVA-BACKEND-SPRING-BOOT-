package in.nirajarmy.LibraryManagementSystem.service;

import in.nirajarmy.LibraryManagementSystem.domain.FineStatus;
import in.nirajarmy.LibraryManagementSystem.domain.FineType;
import in.nirajarmy.LibraryManagementSystem.exception.UserException;
import in.nirajarmy.LibraryManagementSystem.payload.dto.FineDTO;
import in.nirajarmy.LibraryManagementSystem.payload.request.CreateFineRequest;
import in.nirajarmy.LibraryManagementSystem.payload.request.WaiveFineRequest;
import in.nirajarmy.LibraryManagementSystem.payload.response.PageResponse;
import in.nirajarmy.LibraryManagementSystem.payload.response.PaymentInitiateResponse;

import java.util.List;

public interface FineService {

    FineDTO createFine (CreateFineRequest createFineRequest) throws Exception;

    PaymentInitiateResponse payFine (Long fineId, String transactionId)
            throws Exception, UserException;

    void markFineAsPaid (Long fineId, Long amount, String transactionId) throws Exception;

    FineDTO waiveFine (WaiveFineRequest waiveFineRequest)
            throws Exception, UserException;

    List<FineDTO> getMyFines (FineStatus status, FineType type) throws UserException;

    PageResponse<FineDTO> getAllFines(
            FineStatus status,
            FineType type,
            Long userId,
            int page,
            int size
    );
}
