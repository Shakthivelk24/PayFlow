
package com.payflow.payflow_backend.entity;

public enum PaymentStatus {

    CREATED,

    PROCESSING,

    SUCCESS,

    FAILED,

    UNKNOWN,

    CANCELLED,

    REFUNDED,

    PARTIALLY_REFUNDED,

    REQUIRES_REVIEW
}
