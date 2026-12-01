package com.project.razorpay.Vault.controller;


import com.project.razorpay.Vault.dto.Request.TokenizeRequest;
import com.project.razorpay.Vault.dto.Response.TokenizeResponse;
import com.project.razorpay.Vault.service.VaultService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/vault")
public class VaultController {
    private final VaultService vaultService;
    UUID merchantId= UUID.fromString("31f1faa3-2fdd-4a86-b530-9fe99bfe243f");//this will come from the auth token(merchant context)


    @PostMapping("/tokenize")
    public ResponseEntity<TokenizeResponse> tokenize (@Valid @RequestBody TokenizeRequest request)
    {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(vaultService.tokenize(request,merchantId));
    }
}


