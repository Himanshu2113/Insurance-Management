package com.demo.controller;

import com.demo.dto.PolicyRegistrationRequest;
import com.demo.dto.PolicyRegistrationResponse;
import com.demo.dto.PolicySummaryResponse;
import com.demo.dto.RegistrationPreviewResponse;
import com.demo.service.PolicyService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/policies")
public class PolicyController {

    private final PolicyService policyService;

    public PolicyController(PolicyService policyService) {
        this.policyService = policyService;
    }

    /** Dashboard: all policies registered by the logged-in customer. */
    @GetMapping
    public List<PolicySummaryResponse> myPolicies(Authentication authentication) {
        return policyService.listPolicies(authentication.getName());
    }

    /** Pre-populated registration form values for a product. */
    @GetMapping("/preview")
    public RegistrationPreviewResponse preview(
            @RequestParam Long productId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            Authentication authentication) {
        return policyService.preview(authentication.getName(), productId, startDate);
    }

    @PostMapping
    public ResponseEntity<PolicyRegistrationResponse> register(@Valid @RequestBody PolicyRegistrationRequest request,
                                                               Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(policyService.register(authentication.getName(), request));
    }
}
