import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.GetItemRequest;

import java.util.HashMap;
import java.util.Map;

/**
 * dynamic pricing + surge cache sketch
 */
@Service
public class PricingService {

    private final StringRedisTemplate redis;
    private final DynamoDbClient dynamo;
    private final String rulesTable;

    public PricingService(
            StringRedisTemplate redis,
            DynamoDbClient dynamo,
            @Value("${DYNAMO_TABLE_SURGE_RULES:rt_surge_rules}") String rulesTable
    ) {
        this.redis = redis;
        this.dynamo = dynamo;
        this.rulesTable = rulesTable;
    }

    @CircuitBreaker(name = "pricing", fallbackMethod = "fallbackPrice")
    public double getPrice(String zone, double baseFare) {
        String surgeKey = "surge:" + zone;
        String cached = redis.opsForValue().get(surgeKey);
        double surge = cached != null ? Double.parseDouble(cached) : fetchSurgeFromRules(zone);
        return baseFare * surge;
    }

    private double fetchSurgeFromRules(String zone) {
        Map<String, software.amazon.awssdk.services.dynamodb.model.AttributeValue> key = new HashMap<>();
        key.put("zone", software.amazon.awssdk.services.dynamodb.model.AttributeValue.builder().s(zone).build());

        var res = dynamo.getItem(GetItemRequest.builder()
                .tableName(rulesTable)
                .key(key)
                .build());

        if (res.item() == null || !res.item().containsKey("multiplier")) {
            return 1.0;
        }

        try {
            return Double.parseDouble(res.item().get("multiplier").n());
        } catch (Exception e) {
            return 1.0;
        }
    }

    private double fallbackPrice(String zone, double baseFare, Throwable t) {
        // if redis/dynamo/kafka broken, stay safe
        return baseFare;
    }
}
