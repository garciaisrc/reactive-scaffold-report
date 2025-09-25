package co.com.crediya.dynamodb.adapter;

import co.com.crediya.dynamodb.ReportEntity;
import co.com.crediya.model.reportapproved.ReportApproved;
import co.com.crediya.model.reportapproved.gateways.ReportApprovedRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbAsyncTable;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.UpdateItemEnhancedRequest;

@Repository
@RequiredArgsConstructor
public class DynamoDBAdapter implements ReportApprovedRepository {

    private static final String TABLE_NAME = "reports";
    private static final String METRIC_KEY = "total_approved";

    private final DynamoDbEnhancedAsyncClient dynamoDbEnhancedAsyncClient;

    private DynamoDbAsyncTable<ReportEntity> getTable() {
        return dynamoDbEnhancedAsyncClient.table(TABLE_NAME, TableSchema.fromBean(ReportEntity.class));
    }

    @Override
    public Mono<Void> ApprovedApplicationMount(Double approvedAmount) {
        DynamoDbAsyncTable<ReportEntity> table = getTable();

        return Mono.fromFuture(table.getItem(Key.builder().partitionValue(METRIC_KEY).build()))
                .flatMap(existing -> {
                    ReportEntity entity;
                    if (existing == null) {
                        entity = ReportEntity.builder()
                                .metric(METRIC_KEY)
                                .approvedCount(1)
                                .approvedAmount(approvedAmount)
                                .build();
                    } else {
                        entity = existing.toBuilder()
                                .approvedCount(existing.getApprovedCount() + 1)
                                .approvedAmount(existing.getApprovedAmount() + approvedAmount)
                                .build();
                    }

                    return Mono.fromFuture(
                            table.updateItem(
                                    UpdateItemEnhancedRequest.builder(ReportEntity.class)
                                            .item(entity)
                                            .build()
                            )
                    );
                })
                .then();
    }

    @Override
    public Mono<ReportApproved> getReportApproved() {
        DynamoDbAsyncTable<ReportEntity> table = getTable();

        return Mono.fromFuture(
                        table.getItem(Key.builder().partitionValue(METRIC_KEY).build())
                )
                .map(entity -> {
                    if (entity == null) {
                        return ReportApproved.builder()
                                .metric(METRIC_KEY)
                                .approvedAmount(0.0)
                                .approvedCount(0)
                                .build();
                    }
                    return ReportApproved.builder()
                            .metric(entity.getMetric())
                            .approvedAmount(entity.getApprovedAmount())
                            .approvedCount(entity.getApprovedCount())
                            .build();
                });
    }
}