package hospital.service;

/**
 * Abstraction for recording and querying audit trail events (DIP).
 */
public interface AuditLogger {
    boolean record(String actor, String action, String type, String id, String outcome);
    String query(String filter);
    String export(String from, String to);
    int getEntryCount();
}
