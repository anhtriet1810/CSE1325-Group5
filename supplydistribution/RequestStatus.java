package supplydistribution;

/// backend file

/** Where a supply request stands: waiting, delivered, or turned down. */
public enum RequestStatus {
    PENDING,
    FULFILLED,
    DENIED
}
