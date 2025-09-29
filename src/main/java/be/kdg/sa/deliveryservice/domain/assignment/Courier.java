package be.kdg.sa.deliveryservice.domain.assignment;

import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;

@Entity
@Getter
public class Courier {

    private CourierId id;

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
