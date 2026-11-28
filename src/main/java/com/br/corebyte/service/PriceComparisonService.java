package com.br.corebyte.service;

import com.br.corebyte.dto.price.ExternalOfferDTO;
import com.br.corebyte.dto.price.PriceComparisonResponseDTO;
import com.br.corebyte.entity.Product;
import com.br.corebyte.exception.productException.ProductNotFoundException;
import com.br.corebyte.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PriceComparisonService {

    private static final Duration CACHE_TTL = Duration.ofMinutes(20);
    private static final String NOTICE = "These are third-party search results, not Corebyte prices. "
            + "Models, sellers, shipping and availability may differ. Verify details at the merchant site.";

    private final ProductRepository products;
    private final RestClient client;
    private final String apiKey;
    private final Map<String, PriceComparisonResponseDTO> cache = new ConcurrentHashMap<>();

    public PriceComparisonService(
            ProductRepository products,
            @Value("${prices.serpapi.api-key:}") String apiKey) {
        this.products = products;
        this.apiKey = apiKey;
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(8))
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(Duration.ofSeconds(15));
        this.client = RestClient.builder()
                .baseUrl("https://serpapi.com")
                .requestFactory(factory)
                .build();
    }

    public PriceComparisonResponseDTO compareProduct(java.util.UUID productId) {
        Product product = products.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        if (apiKey == null || apiKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "External price comparison is not configured.");
        }

        String query = product.getName().trim();
        String cacheKey = productId + "|" + query;
        PriceComparisonResponseDTO cached = cache.get(cacheKey);
        if (cached != null && cached.fetchedAt().plus(CACHE_TTL).isAfter(Instant.now())) {
            return cached;
        }

        Map<?, ?> body;
        try {
            body = client.get()
                    .uri(uriBuilder -> uriBuilder.path("/search.json")
                            .queryParam("engine", "google_shopping")
                            .queryParam("q", query)
                            .queryParam("gl", "br")
                            .queryParam("hl", "pt-br")
                            .queryParam("api_key", apiKey)
                            .build())
                    .retrieve()
                    .body(Map.class);
        } catch (RestClientException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "External price provider is temporarily unavailable.");
        }

        if (body == null || body.containsKey("error")) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "External price provider returned an error.");
        }

        Object rawResults = body.get("shopping_results");
        if (!(rawResults instanceof List<?>)) {
            rawResults = body.get("inline_shopping_results");
        }
        List<ExternalOfferDTO> offers = new ArrayList<>();
        if (rawResults instanceof List<?> entries) {
            for (Object entry : entries) {
                if (!(entry instanceof Map<?, ?> item)) continue;
                String title = str(item.get("title"));
                String merchant = str(item.get("source"));
                BigDecimal amount = price(item.get("extracted_price"));
                String url = safeHttpUrl(first(item.get("link"), item.get("product_link")));
                if (title.isBlank() || merchant.isBlank() || amount == null || url == null) continue;
                String thumbnail = safeHttpUrl(first(item.get("thumbnail"), item.get("serpapi_thumbnail")));
                offers.add(new ExternalOfferDTO(title, merchant, amount, "BRL", url, thumbnail));
            }
        }
        offers.sort(Comparator.comparing(ExternalOfferDTO::price));
        PriceComparisonResponseDTO result = new PriceComparisonResponseDTO(
                productId, query, "Google Shopping via SerpApi", Instant.now(), NOTICE,
                List.copyOf(offers.stream().limit(8).toList()));
        // A small time-based in-memory cache avoids unnecessary provider calls.
        cache.put(cacheKey, result);
        return result;
    }

    private static Object first(Object preferred, Object fallback) {
        return preferred != null && !preferred.toString().isBlank() ? preferred : fallback;
    }

    private static String str(Object value) {
        return value == null ? "" : value.toString().trim();
    }

    private static BigDecimal price(Object value) {
        if (value == null) return null;
        try {
            BigDecimal amount = new BigDecimal(value.toString());
            return amount.signum() > 0 ? amount : null;
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private static String safeHttpUrl(Object raw) {
        if (raw == null) return null;
        try {
            URI uri = URI.create(raw.toString());
            String scheme = uri.getScheme();
            String host = uri.getHost();
            if (host == null || !("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme))) {
                return null;
            }
            return uri.toString();
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}
