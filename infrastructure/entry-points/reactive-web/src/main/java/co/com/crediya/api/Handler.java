package co.com.crediya.api;

import co.com.crediya.usecase.reportapproved.ReportApprovedUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class Handler {

    private final ReportApprovedUseCase reportApprovedUseCase;

    public Mono<ServerResponse> listenGETUseCase(ServerRequest serverRequest) {
        return reportApprovedUseCase.getReportApproved()
                .flatMap(reportApproved ->
                        ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(reportApproved));

    }

}
