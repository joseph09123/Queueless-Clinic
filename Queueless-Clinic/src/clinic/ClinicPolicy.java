package clinic;

public class ClinicPolicy {
    private int policyID;
    private String cancellationRules;
    private String queueRules;
    private String slotCapacityRules;

    public ClinicPolicy(int policyID, String cancellationRules,
                        String queueRules, String slotCapacityRules) {
        this.policyID = policyID;
        this.cancellationRules = cancellationRules;
        this.queueRules = queueRules;
        this.slotCapacityRules = slotCapacityRules;
    }

    public int getPolicyID() {
        return policyID;
    }

    public String getCancellationRules() {
        return cancellationRules;
    }

    public String getQueueRules() {
        return queueRules;
    }

    public String getSlotCapacityRules() {
        return slotCapacityRules;
    }
}