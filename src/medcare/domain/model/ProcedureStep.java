package medcare.domain.model;

import java.time.LocalDateTime;

public class ProcedureStep extends PlanStep {

    private final String room;

    public ProcedureStep(String title, String description, String room,
                         LocalDateTime plannedAt, Employee responsibleEmployee) {
        super(title, description, plannedAt, responsibleEmployee);
        this.room = requireText(room, "Кабинет");
    }

    public String getRoom() {
        return room;
    }

    @Override
    public String getTypeLabel() {
        return "Процедура";
    }

}
