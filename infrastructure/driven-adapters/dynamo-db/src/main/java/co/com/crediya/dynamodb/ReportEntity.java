package co.com.crediya.dynamodb;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

@DynamoDbBean
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class ReportEntity {

    private String metric;
    private Integer approvedCount;
    private Double approvedAmount;


    @DynamoDbPartitionKey
    @DynamoDbAttribute("metric")
    public String getMetric() {return metric;
    }


    @DynamoDbAttribute("approvedCount")
    public Integer getApprovedCount() {return approvedCount;
    }

    @DynamoDbAttribute("approvedAmount")
    public Double getApprovedAmount(){
        return approvedAmount;
    }
}
