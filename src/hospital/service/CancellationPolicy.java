package hospital.service;

/**
 * Encapsulates clinic cancellation notice and refund calculation rules (SRP).
 */
public class CancellationPolicy {
    private int noticeHours;
    private double lateCancellationPenaltyPercent;

    public CancellationPolicy() {
        this(24, 50.0);
    }

    public CancellationPolicy(int noticeHours, double lateCancellationPenaltyPercent) {
        this.noticeHours = noticeHours;
        this.lateCancellationPenaltyPercent = lateCancellationPenaltyPercent;
    }

    public double calculateRefundPercent(int hoursUntilStart) {
        if (hoursUntilStart >= noticeHours) {
            return 100.0;
        }
        return 100.0 - lateCancellationPenaltyPercent;
    }

    public double calculateRefundAmount(double depositAmount, int hoursUntilStart) {
        if (depositAmount <= 0) {
            return 0.0;
        }
        return depositAmount * calculateRefundPercent(hoursUntilStart) / 100.0;
    }

    public int getNoticeHours() { return noticeHours; }
    public void setNoticeHours(int noticeHours) { this.noticeHours = noticeHours; }
    public double getLateCancellationPenaltyPercent() { return lateCancellationPenaltyPercent; }
    public void setLateCancellationPenaltyPercent(double value) { this.lateCancellationPenaltyPercent = value; }
}
