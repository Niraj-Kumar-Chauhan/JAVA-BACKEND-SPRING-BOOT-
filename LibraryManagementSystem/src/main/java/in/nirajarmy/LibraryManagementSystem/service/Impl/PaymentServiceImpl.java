package in.nirajarmy.LibraryManagementSystem.service.Impl;

import in.nirajarmy.LibraryManagementSystem.domain.PaymentGateway;
import in.nirajarmy.LibraryManagementSystem.domain.PaymentStatus;
import in.nirajarmy.LibraryManagementSystem.event.publisher.PaymentEventPublisher;
import in.nirajarmy.LibraryManagementSystem.mapper.PaymentMapper;
import in.nirajarmy.LibraryManagementSystem.model.Payment;
import in.nirajarmy.LibraryManagementSystem.model.Subscription;
import in.nirajarmy.LibraryManagementSystem.model.User;
import in.nirajarmy.LibraryManagementSystem.payload.dto.PaymentDTO;
import in.nirajarmy.LibraryManagementSystem.payload.request.PaymentInitiateRequest;
import in.nirajarmy.LibraryManagementSystem.payload.request.PaymentVerifyRequest;
import in.nirajarmy.LibraryManagementSystem.payload.response.PaymentInitiateResponse;
import in.nirajarmy.LibraryManagementSystem.payload.response.PaymentLinkResponse;
import in.nirajarmy.LibraryManagementSystem.repository.PaymentRepository;
import in.nirajarmy.LibraryManagementSystem.repository.SubscriptionRepository;
import in.nirajarmy.LibraryManagementSystem.repository.UserRepository;
import in.nirajarmy.LibraryManagementSystem.service.PaymentService;
import in.nirajarmy.LibraryManagementSystem.service.gateway.RazorpayService;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final UserRepository userRepository;

    private final SubscriptionRepository subscriptionRepository;

    private final PaymentRepository paymentRepository;

    private final RazorpayService razorpayService;

    private final PaymentMapper paymentMapper;

    private final PaymentEventPublisher paymentEventPublisher;

    @Override
    public PaymentInitiateResponse initiatePayment(PaymentInitiateRequest request)
            throws Exception {

        User user = userRepository.findById(request.getUserId()).get();

        Payment payment = new Payment();

        payment.setUser(user);
        payment.setPaymentType(request.getPaymentType());
        payment.setGateway(request.getGateway());
        payment.setAmount(request.getAmount());

        payment.setDescription(request.getDescription());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setTransactionId("TXN_" + UUID.randomUUID());
        payment.setInitiatedAt(LocalDateTime.now());


        if (request.getSubscriptionId() != null) {

            Subscription subscription = subscriptionRepository
                    .findById(request.getSubscriptionId())
                    .orElseThrow(
                            () -> new Exception(
                                    "subscription not found"
                            )
                    );

            payment.setSubscription(subscription);
        }

        payment = paymentRepository.save(payment);

        PaymentInitiateResponse response = new PaymentInitiateResponse();

        if (request.getGateway() == PaymentGateway.RAZORPAY) {

            PaymentLinkResponse paymentLinkResponse =
                    razorpayService.createPaymentLink(user, payment);

            response = PaymentInitiateResponse.builder()
                    .paymentId(payment.getId())
                    .gateway(payment.getGateway())
                    .checkoutUrl(paymentLinkResponse.getPayment_link_url())
                    .transactionId(paymentLinkResponse.getPayment_link_id())
                    .description(payment.getDescription())
                    .amount(payment.getAmount())
                    .success(true)
                    .message("Payment initiated successfully")
                    .build();

            payment.setGatewayOrderId(paymentLinkResponse.getPayment_link_id());
        }

        payment.setStatus(PaymentStatus.PROCESSING);
        paymentRepository.save(payment);

        // payment initiate event (TODO)

        return response;
    }

    @Override
    public PaymentDTO verifyPayment(PaymentVerifyRequest request) throws Exception {

        JSONObject paymentDetails = razorpayService.fetchPaymentDetails(
                request.getRazorpayPaymentId()
        );

        JSONObject notes = paymentDetails.getJSONObject("notes");

        // Access specific fields inside 'notes'

        Long paymentId = Long.parseLong(notes.optString("payment_id"));

        Payment payment = paymentRepository.findById(paymentId).get();

        boolean isValid =
                razorpayService.isValidPayment(request.getRazorpayPaymentId());

        if (PaymentGateway.RAZORPAY == payment.getGateway()) {

            if (isValid) {

                payment.setGatewayOrderId(request.getRazorpayPaymentId());

            }
        }

        if (isValid) {

            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setCompletedAt(LocalDateTime.now());
            payment = paymentRepository.save(payment);

            // publish payment success event todo
            paymentEventPublisher.publishPaymentSuccessEvent(payment);
        }

        return paymentMapper.toDTO(payment);
    }

    @Override
    public Page<PaymentDTO> getAllPayments(Pageable pageable) {

        Page<Payment> payments = paymentRepository.findAll(pageable);

        return payments.map(paymentMapper::toDTO);
    }
}
