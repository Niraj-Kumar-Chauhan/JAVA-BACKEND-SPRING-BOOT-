package in.nirajarmy.LibraryManagementSystem.service;

import in.nirajarmy.LibraryManagementSystem.payload.dto.PaymentDTO;
import in.nirajarmy.LibraryManagementSystem.payload.request.PaymentInitiateRequest;
import in.nirajarmy.LibraryManagementSystem.payload.request.PaymentVerifyRequest;
import in.nirajarmy.LibraryManagementSystem.payload.response.PaymentInitiateResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PaymentService {

    PaymentInitiateResponse initiatePayment (PaymentInitiateRequest request)
            throws Exception;

    PaymentDTO verifyPayment (PaymentVerifyRequest request) throws Exception;

    Page<PaymentDTO> getAllPayments(Pageable pageable);
}
