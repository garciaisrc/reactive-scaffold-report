package co.com.crediya.sqs.listener;

import co.com.crediya.usecase.reportapproved.ReportApprovedUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;



import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class SQSProcessor implements Function<Message, Mono<Void>> {

    private final ReportApprovedUseCase reportApprovedUseCase;

    private final ObjectMapper objectMapper;

    @Override
    public Mono<Void> apply(Message message) {
        try {
            JsonNode json = (JsonNode) objectMapper.readTree(message.body());
            double approvedAmount = json.get("approvedAmount").asDouble();

            return reportApprovedUseCase.ApprovedApplicationMount(approvedAmount)
                    .doOnSuccess(v -> System.out.println("Reporte actualizado con monto: " + approvedAmount))
                    .doOnError(e -> System.err.println("Error procesando mensaje: " + e.getMessage()));
        } catch (Exception e) {
            return Mono.error(e);
        }
    }
}