package com.project.razorpay.Payment.gateway.adapter;

import com.project.razorpay.Payment.gateway.PaymentAdapter;
import com.project.razorpay.Payment.gateway.dto.PaymentRequest;
import com.project.razorpay.Payment.gateway.dto.PaymentResult;
import com.project.razorpay.Payment.processor.dto.PaymentProcessorResponse;
import com.project.razorpay.Vault.service.VaultService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class CardPaymentAdapter implements PaymentAdapter {

    private final VaultService vaultService;//using the vault service we will charge


    @Override
    public PaymentResult initiate(PaymentRequest request)
    {
        String token=(String)request.methodDetails().get("token");//using this token we are calling the vault service
       PaymentProcessorResponse response= vaultService.charge(request.paymentId(),token,request.amount(),request.methodDetails());

        return switch(response){
            case PaymentProcessorResponse.Success success -> new PaymentResult.Success(success.bankReference());
            case PaymentProcessorResponse.Failure failure->  new PaymentResult.Failure(failure.errorCode(), failure.errorDescription());
            case PaymentProcessorResponse.Pending pending -> new PaymentResult.Pending(pending.processorReference());

        };


    }

    @Override
    public PaymentResult capture(UUID paymentId) {
        return null;
    }
}
