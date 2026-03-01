package com.insurance.claim.dto;

public class ClaimRequest {
    private String policyNumber;
    private Double amount;
    private String reason;

    public ClaimRequest() {}

    public ClaimRequest(String policyNumber, Double amount, String reason) {
        this.policyNumber = policyNumber;
        this.amount = amount;
        this.reason = reason;
    }

    public String getPolicyNumber() { return policyNumber; }
    public void setPolicyNumber(String policyNumber) { this.policyNumber = policyNumber; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
