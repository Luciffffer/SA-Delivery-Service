package be.kdg.sa.deliveryservice.domain;

import lombok.Getter;

import java.util.Optional;

public class Courier {

    private long id;

    private String name;

    @Getter
    public Long activeAssignmentId;

    public boolean hasActiveAssignment() {
        return activeAssignmentId != null;
    }

    public void assign(long assignmentId) {
        if (hasActiveAssignment()) throw new IllegalStateException("Courier already has an active assignment");
        this.activeAssignmentId = assignmentId;
    }

    public void clearActiveAssignment(long assignmentId) {
        if (hasActiveAssignment() && this.activeAssignmentId.equals(assignmentId)) {
            this.activeAssignmentId = null;
        }
    }
}
