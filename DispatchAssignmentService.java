import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.data.redis.core.StringRedisTemplate;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * tiny sketch of dispatch logic
 * not production, but enough to show you know the pattern
 */
@Service
public class DispatchAssignmentService {

    private final StringRedisTemplate redis;
    private final DynamoDbClient dynamo;
    private final String assignmentsTable;

    public DispatchAssignmentService(
            StringRedisTemplate redis,
            DynamoDbClient dynamo,
            @Value("${DYNAMO_TABLE_ASSIGNMENTS:rt_assignments}") String assignmentsTable
    ) {
        this.redis = redis;
        this.dynamo = dynamo;
        this.assignmentsTable = assignmentsTable;
    }

    @KafkaListener(topics = "${KAFKA_DISPATCH_TOPIC:orders}", groupId = "dispatch-service")
    public void onOrderEvent(String payload) {
        // parse order id, location etc (placeholder)
        String orderId = "extracted-order-id";
        String chosenRider = pickRider(orderId);

        if (chosenRider == null) {
            return;
        }

        writeAssignment(orderId, chosenRider);
        // push event / metrics etc
    }

    private String pickRider(String orderId) {
        // read nearby riders from redis
        // choose cheapest / closest
        // keep this tiny as placeholder
        return redis.opsForSet().pop("riders:near:" + orderId);
    }

    private void writeAssignment(String orderId, String riderId) {
        Map<String, software.amazon.awssdk.services.dynamodb.model.AttributeValue> item =
                new HashMap<>();
        item.put("order_id", software.amazon.awssdk.services.dynamodb.model.AttributeValue.builder().s(orderId).build());
        item.put("rider_id", software.amazon.awssdk.services.dynamodb.model.AttributeValue.builder().s(riderId).build());
        item.put("assigned_at", software.amazon.awssdk.services.dynamodb.model.AttributeValue.builder().s(Instant.now().toString()).build());

        dynamo.putItem(PutItemRequest.builder()
                .tableName(assignmentsTable)
                .item(item)
                .build());
    }
}
