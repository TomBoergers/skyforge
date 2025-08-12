package org.skyforge.backend.api;

import org.skyforge.backend.client.CoflApiClient;
import org.skyforge.backend.model.ProfitResult;
import org.skyforge.backend.service.ForgeCalculatorService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

@RestController
public class ForgeController {
    private final ForgeCalculatorService calculatorService;
    private final CoflApiClient coflApiClient;

    public ForgeController(ForgeCalculatorService calculatorService, CoflApiClient coflApiClient) {
        this.calculatorService = calculatorService;
        this.coflApiClient = coflApiClient;
    }

    @GetMapping("/api/forge/sample")
    public ProfitResult getForgeSample() {
        return calculatorService.sample();
    }

    @GetMapping("/api/sky/lbin/{itemTag}")
    public Map<String, Object> lbin(@PathVariable String itemTag) {
        BigDecimal lbin = coflApiClient.getLowestBin(itemTag);
        return Map.of("itemTag", itemTag, "lowestBin", lbin);
    }
}
