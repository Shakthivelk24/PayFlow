
package com.payflow.payflow_backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CreatePaymentRequest {

    @NotNull(message = "Amount is required")
    @Min(value = 100, message = "Minimum payment amount is 100 paise")
    private Long amount;

    @NotBlank(message = "Currency is required")
    @Pattern(
        regexp = "INR",
        message = "Only INR currency is supported"
    )
    private String currency;

    @NotBlank(message = "Payment method is required")
    @Pattern(
        regexp = "UPI_SIMULATED|CARD_SIMULATED|WALLET_SIMULATED",
        message = "Unsupported payment method"
    )
    private String paymentMethod;

    @Size(max = 100, message = "Customer reference cannot exceed 100 characters")
    private String customerReference;

    public Long getAmount() {
        return amount;
    }

    public void setAmount(Long amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getCustomerReference() {
        return customerReference;
    }

    public void setCustomerReference(String customerReference) {
        this.customerReference = customerReference;
    }
}
