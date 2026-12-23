package kz.janapost.autotest.web;

import kz.janapost.autotest.service.orders.TestOrderService;
import kz.janapost.autotest.service.orders.OrderVerificationService;
import kz.janapost.autotest.domain.orders.TestOrder;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Test orders")
@SecurityRequirement(name = "bearerAuth")
public class OrderController {
    private final TestOrderService orders;
    private final OrderVerificationService verification;
    @GetMapping("/targets") public List<TestOrderService.Target> targets() { return orders.targets(); }
    @PostMapping("/generate") public TestOrder generate() { return orders.generate(); }
    @PostMapping("/preview") public TestOrderService.Preview preview(@Valid @RequestBody TestOrderService.OrderRequest request) { return orders.preview(request); }
    @PostMapping("/send") public TestOrderService.Submission send(@Valid @RequestBody TestOrderService.OrderRequest request) { return orders.send(request); }
    @PostMapping("/verify") public OrderVerificationService.VerificationResult verify(
            @Valid @RequestBody OrderVerificationService.VerificationRequest request) {
        return verification.verify(request);
    }
}
