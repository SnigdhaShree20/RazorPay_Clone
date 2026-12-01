package com.project.razorpay.Vault.dto.Response;

import com.project.razorpay.Common.enums.CardBrand;

public record TokenizeResponse (
        String token,
        String lastFour,
        CardBrand brand,
        Integer expiryMonth,
        Integer expiryYear
){
}
