package in.nirajarmy.LibraryManagementSystem.controller;


import in.nirajarmy.LibraryManagementSystem.domain.FineStatus;
import in.nirajarmy.LibraryManagementSystem.domain.FineType;
import in.nirajarmy.LibraryManagementSystem.exception.UserException;
import in.nirajarmy.LibraryManagementSystem.payload.dto.FineDTO;
import in.nirajarmy.LibraryManagementSystem.payload.request.CreateFineRequest;
import in.nirajarmy.LibraryManagementSystem.payload.request.WaiveFineRequest;
import in.nirajarmy.LibraryManagementSystem.payload.response.PageResponse;
import in.nirajarmy.LibraryManagementSystem.payload.response.PaymentInitiateResponse;
import in.nirajarmy.LibraryManagementSystem.service.FineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/fines")
public class FineController {

    private final FineService fineService;

    @PostMapping
    public ResponseEntity<?> createFine
            (
                    @Valid @RequestBody CreateFineRequest fineRequest
            ) throws Exception {

        FineDTO fineDTO = fineService.createFine(fineRequest);

        return ResponseEntity.ok(fineDTO);
    }

    @PostMapping("/{userId}/pay")
    public ResponseEntity<?> payFine
            (
                    @PathVariable Long fineId,
                    @RequestParam(required = false) String transactionId
            ) throws UserException, Exception {

        PaymentInitiateResponse response = fineService.payFine(fineId, transactionId);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/waive")
    public ResponseEntity<?> waiveFine
            (@Valid @RequestBody WaiveFineRequest waiveFineRequest)
            throws UserException, Exception {

        FineDTO fineDTO = fineService.waiveFine(waiveFineRequest);

        return ResponseEntity.ok(fineDTO);
    }

    @GetMapping("/my")
    public ResponseEntity<?> getMyFines
            (
                    @RequestParam(required = false) FineStatus status,
                    @RequestParam(required = false) FineType type
            ) throws UserException {
        List<FineDTO> fineDTOS = fineService.getMyFines(status, type);

        return ResponseEntity.ok(fineDTOS);
    }

    @GetMapping
    public ResponseEntity<?> getAllFines
            (
                    @RequestParam(required = false) FineStatus status,
                    @RequestParam(required = false) FineType type,
                    @RequestParam(required = false) Long userId,
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "20") int size
            ) {

        PageResponse<FineDTO> fineDTOPageResponse
                = fineService.getAllFines(status, type, userId, page, size );

        return ResponseEntity.ok(fineDTOPageResponse);
    }
}
