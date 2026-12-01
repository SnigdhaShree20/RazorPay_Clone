package com.project.razorpay.Vault.entity;


import com.project.razorpay.Common.entity.BaseEntity;
import com.project.razorpay.Common.enums.CardBrand;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name="vault_card")
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class VaultCard  extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID uuid;

    @Column(nullable=false,length=4)
    private String lastFour;

    @Column(nullable=false,length=6)
    private String bin;//first 6 digits of the card

    @Column(nullable=false)
    private byte[] encryptedPan;

    @Column(nullable=false)
    private byte[] encryptedDek;

    @Column(nullable=false)
    private CardBrand brand;

    @Column(nullable=false)
    private String expiryMonth;

    @Column(nullable=false)
    private String expiryYear;

    @Column(nullable=false)
    private String cardHolderName;


    private LocalDateTime deletedAt;


}
