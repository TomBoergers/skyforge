package org.skyforge.backend.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;

@Component
public class CoflApiClient {
    private final WebClient coflWebClient;
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public CoflApiClient(@Qualifier("coflWebClient") WebClient webclient) {
        this.coflWebClient = webclient;
    }

    public BigDecimal getLowestBin(String itemTag) {
        String raw = coflWebClient.get()
                .uri("/item/price/{itemTag}/bin", itemTag)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        if  (raw == null || raw.isEmpty()) {
            throw new IllegalStateException("Could not get lowest bib for tag " + itemTag);
        }

        try { return new BigDecimal(raw.trim()); }
        catch (NumberFormatException ignore) {}

        try {
            JsonNode n = objectMapper.readTree(raw);

            // akzeptiere mehrere mögliche Felder
            for (String k : new String[]{"lowestBin", "bin", "price", "lowest", "secondLowest", "lbin"}) {
                if (n.has(k) && n.get(k).isNumber()) {
                    return n.get(k).decimalValue();
                }
            }

            // Fallback: irgendein numerisches Feld nehmen
            var it = n.fields();
            while (it.hasNext()) {
                var e = it.next();
                if (e.getValue().isNumber()) return e.getValue().decimalValue();
            }

            throw new IllegalStateException("No numeric field in response: " + raw);

        } catch (Exception e) {
            throw new IllegalStateException("Cannot parse response: " + raw, e);
        }
    }
}
