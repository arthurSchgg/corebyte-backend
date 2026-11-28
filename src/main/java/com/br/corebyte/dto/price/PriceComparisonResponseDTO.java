package com.br.corebyte.dto.price;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record PriceComparisonResponseDTO(
        UUID productId,
        String searchTerm,
        String provider,
        Instant fetchedAt,
        String notice,
        List<ExternalOfferDTO> offers
) {}
