package co.com.crediya.usecase.reportapproved;

import co.com.crediya.model.reportapproved.ReportApproved;
import co.com.crediya.model.reportapproved.gateways.ReportApprovedRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class ReportApprovedUseCase {

    private final ReportApprovedRepository reportApprovedRepository;

    public Mono<Void>ApprovedApplicationMount(Double approvedAmount){
        return reportApprovedRepository.ApprovedApplicationMount(approvedAmount);
    }
    public Mono<ReportApproved>getReportApproved(){
        return reportApprovedRepository.getReportApproved();
    }
}
