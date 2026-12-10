package in.nirajarmy.LibraryManagementSystem.service.Impl;

import in.nirajarmy.LibraryManagementSystem.domain.FineStatus;
import in.nirajarmy.LibraryManagementSystem.domain.FineType;
import in.nirajarmy.LibraryManagementSystem.domain.PaymentGateway;
import in.nirajarmy.LibraryManagementSystem.domain.PaymentType;
import in.nirajarmy.LibraryManagementSystem.exception.UserException;
import in.nirajarmy.LibraryManagementSystem.mapper.FineMapper;
import in.nirajarmy.LibraryManagementSystem.model.BookLoan;
import in.nirajarmy.LibraryManagementSystem.model.Fine;
import in.nirajarmy.LibraryManagementSystem.model.User;
import in.nirajarmy.LibraryManagementSystem.payload.dto.FineDTO;
import in.nirajarmy.LibraryManagementSystem.payload.request.CreateFineRequest;
import in.nirajarmy.LibraryManagementSystem.payload.request.PaymentInitiateRequest;
import in.nirajarmy.LibraryManagementSystem.payload.request.WaiveFineRequest;
import in.nirajarmy.LibraryManagementSystem.payload.response.PageResponse;
import in.nirajarmy.LibraryManagementSystem.payload.response.PaymentInitiateResponse;
import in.nirajarmy.LibraryManagementSystem.repository.BookLoanRepository;
import in.nirajarmy.LibraryManagementSystem.repository.FineRepository;
import in.nirajarmy.LibraryManagementSystem.service.FineService;
import in.nirajarmy.LibraryManagementSystem.service.PaymentService;
import in.nirajarmy.LibraryManagementSystem.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;


@Service
@RequiredArgsConstructor
public class FineServiceImpl implements FineService {

    private final BookLoanRepository bookLoanRepository;

    private final FineRepository fineRepository;

    private final FineMapper fineMapper;

    private final UserService userService;

    private final PaymentService paymentService;

    @Override
    public FineDTO createFine(CreateFineRequest createFineRequest)
            throws Exception {

//        1. validate book loan exists
        BookLoan bookLoan = bookLoanRepository
                .findById(createFineRequest.getBookLoanId())
                .orElseThrow(
                        () -> new Exception("Book loan doesn't exists")
                );

//        2. create fine
        Fine fine = Fine.builder()
                .bookLoan(bookLoan)
                .user(bookLoan.getUser())
                .type(createFineRequest.getType())
                .amount(createFineRequest.getAmount())
                .status(FineStatus.PENDING)
                .reason(createFineRequest.getReason())
                .notes(createFineRequest.getNotes())
                .build();

        Fine savedFine = fineRepository.save(fine);

        return fineMapper.toDTO(savedFine);
    }

    @Override
    public PaymentInitiateResponse payFine(Long fineId, String transactionId)
            throws Exception, UserException {

//        1. validate fine exist
        Fine fine = fineRepository.findById(fineId)
                .orElseThrow(
                        () -> new Exception("Fine doesn't exists")
                );

//        2. check already paid
        if (fine.getStatus().equals(FineStatus.PAID)) {

            throw new Exception("fine already paid");
        }

        if (fine.getStatus().equals(FineStatus.WAIVED)) {

            throw new Exception("fine waived");
        }

//        3. initiate payment

        User user = userService.getCurrentUser();

        PaymentInitiateRequest request =
                PaymentInitiateRequest.builder()
                        .userId(user.getId())
                        .fineId(fine.getId())
                        .paymentType(PaymentType.FINE)
                        .gateway(PaymentGateway.RAZORPAY)
                        .amount(fine.getAmount())
                        .description("library fine payment")
                        .build();

        return paymentService.initiatePayment(request);
    }

    @Override
    public void markFineAsPaid(Long fineId, Long amount, String transactionId)
            throws Exception {

        Fine fine = fineRepository.findById(fineId)
                .orElseThrow(
                        () -> new Exception("Fine not found with Id: " + fineId)
                );

        // Apply payment amount safely
        fine.applyPayment(amount);
        fine.setTransactionId(transactionId);
        fine.setStatus(FineStatus.PAID);
        fine.setUpdatedAt(LocalDateTime.now());

        fineRepository.save(fine);

    }

    @Override
    public FineDTO waiveFine(WaiveFineRequest waiveFineRequest)
            throws Exception, UserException {

//        1. validate fine exist
        Fine fine = fineRepository.findById(waiveFineRequest.getFineId())
                .orElseThrow(
                        () -> new Exception("fine not found with id: ")
                );

//        2. check if already waived of paid
        if (fine.getStatus() == FineStatus.WAIVED) {

            throw new Exception("Fine has  already been waived");
        }

        if (fine.getStatus() == FineStatus.PAID) {

            throw new Exception("Fine has already been paid and cannot be waived");
        }

//        3. waive the fine
        User currentAdmin = userService.getCurrentUser();
        fine.waive(currentAdmin, waiveFineRequest.getReason());

        Fine savedFine = fineRepository.save(fine);

        return fineMapper.toDTO(savedFine);
    }

    @Override
    public List<FineDTO> getMyFines(FineStatus status, FineType type)
            throws UserException {

        User currentUser = userService.getCurrentUser();

        List<Fine> fines;

        // Apply filter based on parameter
        if (status != null && type != null) {
            // Both filters
            fines = fineRepository.findByUserId (currentUser.getId()).stream()
                    .filter(f -> f.getStatus() == status && f.getType() == type)
                    .toList();

        } else if (status != null) {
            // status filter only
            fines = fineRepository.findByUserId(currentUser.getId()).stream()
                    .filter(f -> f.getStatus() == status)
                    .toList();

        }else if (type != null) {
            // type filter only
            fines = fineRepository.findByUserIdAndType (currentUser.getId(), type);
        }else {

            // No filter - all fines for user
            fines = fineRepository.findByUserId(currentUser.getId());
        }

        return fines.stream()
                .map(fineMapper :: toDTO)
                .toList();
    }

    @Override
    public PageResponse<FineDTO> getAllFines
            (FineStatus status, FineType type, Long userId, int page, int size) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("createdAt").descending()
        );

        Page<Fine> finePage = fineRepository.findAllWithFilters(
                userId,
                status,
                type,
                pageable
        );

        return convertToPageResponse (finePage);
    }

    private PageResponse<FineDTO> convertToPageResponse (Page<Fine> finePage) {

        List<FineDTO> fineDTOS = finePage.getContent()
                .stream()
                .map(fineMapper :: toDTO)
                .toList();

        return new PageResponse<>(
                fineDTOS,
                finePage.getNumber(),
                finePage.getSize(),
                finePage.getTotalElements(),
                finePage.getTotalPages(),
                finePage.isLast(),
                finePage.isFirst(),
                finePage.isEmpty()
        );
    }
}
