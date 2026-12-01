package com.project.razorpay.Vault.service;

import com.project.razorpay.Common.entity.Money;
import com.project.razorpay.Payment.processor.dto.PaymentProcessorResponse;
import com.project.razorpay.Vault.dto.Request.TokenizeRequest;
import com.project.razorpay.Vault.dto.Response.TokenizeResponse;

import java.util.Map;
import java.util.UUID;

public interface VaultService {
    TokenizeResponse tokenize(TokenizeRequest request, UUID merchantId);

    PaymentProcessorResponse charge(UUID paymentId,String token, Money amount, Map<String, Object> stringObjectMap);


}
