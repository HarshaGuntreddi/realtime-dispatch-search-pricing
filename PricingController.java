import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PricingController {

    private final PricingService pricing;

    public PricingController(PricingService pricing) {
        this.pricing = pricing;
    }

    @GetMapping("/price/quote")
    public double quote(
            @RequestParam String zone,
            @RequestParam double base
    ) {
        return pricing.getPrice(zone, base);
    }
}
