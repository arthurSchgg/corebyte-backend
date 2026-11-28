package com.br.corebyte.dto.price;

import java.math.BigDecimal;

/** Merchant listing discovered by Google Shopping. It is NOT Corebyte checkout pricing. */
public record ExternalOfferDTO(
        String title,
        String merchant,
        BigDecimal price,
        String currency,
        String offerUrl,
        String imageUrl
) {}
