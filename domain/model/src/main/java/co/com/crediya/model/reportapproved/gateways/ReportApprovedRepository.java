package co.com.crediya.model.reportapproved.gateways;

import co.com.crediya.model.reportapproved.ReportApproved;
import reactor.core.publisher.Mono;

public interface ReportApprovedRepository {
    Mono<Void>ApprovedApplicationMount(Double approvedAmount);
    Mono<ReportApproved>getReportApproved();

}
