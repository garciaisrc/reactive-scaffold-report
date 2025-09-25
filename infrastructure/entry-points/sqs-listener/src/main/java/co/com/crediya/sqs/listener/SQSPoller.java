package co.com.crediya.sqs.listener;

import co.com.crediya.sqs.listener.config.SQSProperties;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;

import java.time.Duration;

@Component
@RequiredArgsConstructor
public class SQSPoller {

    private final SqsAsyncClient sqsClient;
    private final SQSProperties properties;
    private final SQSProcessor processor;

    @PostConstruct
    public void startPolling() {
        Flux.interval(Duration.ZERO, Duration.ofSeconds(2))
                .flatMap(tick -> receiveMessages())
                .flatMap(processor::apply)
                .onErrorContinue((e, obj) -> System.err.println("Error al procesar mensaje: " + e.getMessage()))
                .subscribe();
    }

    private Flux<Message> receiveMessages() {
        return Mono.fromFuture(() -> sqsClient.receiveMessage(
                        ReceiveMessageRequest.builder()
                                .queueUrl(properties.queueUrl())
                                .waitTimeSeconds(properties.waitTimeSeconds())
                                .maxNumberOfMessages(properties.maxNumberOfMessages())
                                .visibilityTimeout(properties.visibilityTimeoutSeconds())
                                .build()
                ))
                .flatMapMany(response -> Flux.fromIterable(response.messages()))
                .flatMap(this::deleteAfterProcessing);
    }

    private Mono<software.amazon.awssdk.services.sqs.model.Message> deleteAfterProcessing(
            software.amazon.awssdk.services.sqs.model.Message message) {
        return Mono.fromFuture(() -> sqsClient.deleteMessage(
                        DeleteMessageRequest.builder()
                                .queueUrl(properties.queueUrl())
                                .receiptHandle(message.receiptHandle())
                                .build()
                ))
                .thenReturn(message)
                .doOnSuccess(m -> System.out.println("Mensaje eliminado de la cola"));
    }
}

