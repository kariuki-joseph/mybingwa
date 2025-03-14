package com.example.bingwahybrid.domain.enums

enum class AccountHealthStatus {
    HEALTHY,
    EXPIRED,          // Subscription expired, warn user
    PAYMENT_PENDING,  // Payment issue, warn user
    RESTRICTED,       // Limited access, warn user
    SUSPENDED,        // Policy violation, force logout
    BANNED,           // Permanent ban, force logout
    TERMINATED,       // Account deleted, force logout
    FRAUD_SUSPECTED   // Security risk, force logout
}
