package clinic;

public interface QueueManagement {
    QueueEntry checkInPatient(int patientId);
    QueueEntry updateQueueStatus(int queueId, String status);
}
