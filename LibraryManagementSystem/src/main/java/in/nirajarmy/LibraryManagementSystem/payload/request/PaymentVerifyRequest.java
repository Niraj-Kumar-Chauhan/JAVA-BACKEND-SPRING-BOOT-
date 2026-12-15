package in.nirajarmy.LibraryManagementSystem.payload.request;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentVerifyRequest {

    private String razorpayPaymentId;


    // stripe specific field
    private String stripePaymentIntentId;
    private String getStripePaymentIntentStatus;
}
