package healthcentre.model;

public interface QueueEligible {
    int MAX_PRIORITY = 130;

    int calculatePriority();
}
