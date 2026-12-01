package com.project.razorpay.Vault.dto.Request;

import com.project.razorpay.Vault.validation.ExpiryYear;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.LuhnCheck;

import java.util.UUID;

public record TokenizeRequest (

        @NotBlank(message="PAN is required")
        @LuhnCheck(message="Invalid card number")
        @Pattern(regexp="^[0-9]{13,19}$",message="PAN length is invalid")
    String pan,

    @NotBlank(message="CVV is required")
    @Pattern(regexp="^[0-9]{3,4}",message="CVV length is invalid")
    String cvv,

    @NotNull(message="Expiry Month is required")
    @Min(value=1,message="Expiry month can only be between 1 to 12")
        @Max(value=12,message="Expiry month can only be between 1 to 12")
    Integer expiryMonth,

        @NotNull(message="Expiry Month is required")
        @ExpiryYear
    Integer expiryYear,

    UUID customerId,

        @Size(min=3,message="Card Holder name should have atleast 3 characters")
        String cardHolderName
)
{

}
