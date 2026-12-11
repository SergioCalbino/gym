package com.sergio.gym.infrastructure.in.web.order;

import com.sergio.gym.application.port.in.PayOrderUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final PayOrderUseCase payOrderUseCase;

    @PostMapping("/{orderId}/pay")
    public ResponseEntity<Void> pay(@PathVariable UUID orderId) {
        payOrderUseCase.pay(orderId);
        return ResponseEntity.noContent().build();
    }
}
