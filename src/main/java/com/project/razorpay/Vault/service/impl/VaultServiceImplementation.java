package com.project.razorpay.Vault.service.impl;

import com.project.razorpay.Common.entity.Money;
import com.project.razorpay.Common.enums.CardBrand;
import com.project.razorpay.Common.exceptions.ResourceNotFoundException;
import com.project.razorpay.Common.util.RandomizerUtil;
import com.project.razorpay.Payment.processor.PaymentProcessorRouter;
import com.project.razorpay.Payment.processor.dto.PaymentProcessorRequest;
import com.project.razorpay.Payment.processor.dto.PaymentProcessorResponse;
import com.project.razorpay.Vault.config.VaultEncryptionConfig;
import com.project.razorpay.Vault.dto.Request.TokenizeRequest;
import com.project.razorpay.Vault.dto.Response.TokenizeResponse;
import com.project.razorpay.Vault.entity.CardToken;
import com.project.razorpay.Vault.entity.VaultCard;
import com.project.razorpay.Vault.repository.CardTokenRepository;
import com.project.razorpay.Vault.repository.VaultCardRepository;
import com.project.razorpay.Vault.service.VaultService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.encrypt.BytesEncryptor;
import org.springframework.security.crypto.keygen.KeyGenerators;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j

public class VaultServiceImplementation implements VaultService {

    private final CardTokenRepository cardTokenRepository;
    private final VaultCardRepository vaultCardRepository;
    private final BytesEncryptor dekEncryptor;
    private final PaymentProcessorRouter paymentProcessorRouter;

    @Override
    public TokenizeResponse tokenize(TokenizeRequest request, UUID merchantId) {

        String lastFour= request.pan().substring(request.pan().length() - 4);
        String bin=request.pan().substring(0,6);
        CardBrand cardBrand = detectBrand(request.pan());

        byte[] dek= KeyGenerators.secureRandom(32).generateKey();
        byte[] encryptedPan= VaultEncryptionConfig.panEncryptor(dek)
                .encrypt(request.pan().getBytes(StandardCharsets.UTF_8));
        byte[] encryptedDek=dekEncryptor.encrypt(encryptedPan);

        VaultCard vaultCard = VaultCard.builder()
                .brand(cardBrand)
                .expiryYear(request.expiryYear().toString())
                .expiryMonth(request.expiryMonth().toString())
                .bin(bin)
                .lastFour(lastFour)
                .encryptedDek(encryptedDek)
                .encryptedPan(encryptedPan)
                .cardHolderName(request.cardHolderName())
                .build();

        vaultCardRepository.save(vaultCard);
        String token = "tok_" + RandomizerUtil.randomnBase64(32);

        CardToken card=CardToken.builder()
                        .vaultCard(vaultCard)
                        .token(token)
                        .customer(request.customerId())
                        .merchant(merchantId)
                        .build();
      cardTokenRepository.save(card);

      return new TokenizeResponse(token,lastFour,cardBrand,
              request.expiryMonth(),request.expiryYear()
              );


    }

    @Override
    public PaymentProcessorResponse charge(UUID paymentId,String token, Money amount, Map<String, Object> methodDetails) {
        //we take the token and decrypt it
        CardToken cardToken=cardTokenRepository.findByTokenAndRevokedAtIsNull(token).orElseThrow(()-> new ResourceNotFoundException("cardToken",token));
        VaultCard vaultCard=cardToken.getVaultCard();
        //we already have the encrypted dek in the vault card
        byte[] panBytes= null;
        try{
        byte[] dek=dekEncryptor.decrypt(vaultCard.getEncryptedPan());
        panBytes=VaultEncryptionConfig.panEncryptor(dek).decrypt(vaultCard.getEncryptedPan());

        String pan= new String (panBytes, StandardCharsets.UTF_8);//we cant log it and as soon as we are done with it we have to garbage collect it
        String expiry= vaultCard.getExpiryMonth()+"/"+vaultCard.getExpiryYear();
        //vault service    will call the payment processor request -> the request will call the third party services -> return the payment response

        PaymentProcessorRequest paymentProcessorRequest = PaymentProcessorRequest.card(paymentId,pan,expiry,amount,methodDetails);
        PaymentProcessorResponse response=paymentProcessorRouter.charge(paymentProcessorRequest);
        log.info("Vault charge registered ,token={}****",token.substring(0,4));

        //to keep it as a secret
        return response;}
        catch(Exception e)
        {   log.warn("Vault charge failed, token={}****",token.substring(0,4));
            return new PaymentProcessorResponse.Failure("VAULT_CHARGE_FAILED",e.getMessage());
        }
        finally{
           if(panBytes!=null) Arrays.fill(panBytes, (byte)0);
        }

    }

    private CardBrand detectBrand(String pan) {
        if(pan.startsWith("4")) return CardBrand.VISA;
        if(pan.startsWith("5")||pan.startsWith("2")) return CardBrand.MASTERCARD;
        if(pan.startsWith("37")||pan.startsWith("34")) return CardBrand.AMEX;
        return CardBrand.RUPAY;
    }
}
