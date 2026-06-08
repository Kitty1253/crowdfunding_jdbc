package com.crowdfunding.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * POJO-модель таблицы crowdfunding.contributions
 */
public class Contribution {
    private int contributionId;
    private int sponsorId;
    private int lotId;
    private BigDecimal amount;
    private LocalDateTime paymentDate;
    private String paymentStatus;

    public Contribution(int sponsorId, int lotId, BigDecimal amount,
                        LocalDateTime paymentDate, String paymentStatus) {
        this.sponsorId = sponsorId;
        this.lotId = lotId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentStatus = paymentStatus;
    }

    public Contribution(int contributionId, int sponsorId, int lotId, BigDecimal amount,
                        LocalDateTime paymentDate, String paymentStatus) {
        this.contributionId = contributionId;
        this.sponsorId = sponsorId;
        this.lotId = lotId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentStatus = paymentStatus;
    }

    public int getContributionId()                       { return contributionId; }
    public void setContributionId(int id)                { this.contributionId = id; }
    public int getSponsorId()                            { return sponsorId; }
    public void setSponsorId(int sponsorId)              { this.sponsorId = sponsorId; }
    public int getLotId()                                { return lotId; }
    public void setLotId(int lotId)                      { this.lotId = lotId; }
    public BigDecimal getAmount()                        { return amount; }
    public void setAmount(BigDecimal amount)             { this.amount = amount; }
    public LocalDateTime getPaymentDate()                { return paymentDate; }
    public void setPaymentDate(LocalDateTime d)          { this.paymentDate = d; }
    public String getPaymentStatus()                     { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus)   { this.paymentStatus = paymentStatus; }

    @Override
    public String toString() {
        return String.format(
                "Contribution{id=%d, sponsorId=%d, lotId=%d, amount=%s, status='%s'}",
                contributionId, sponsorId, lotId, amount, paymentStatus);
    }
}
