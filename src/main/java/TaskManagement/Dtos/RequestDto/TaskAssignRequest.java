package TaskManagement.Dtos.RequestDto;

import TaskManagement.Enum.TaskPriority;
import lombok.Data;

import java.time.LocalDate;


@Data
public class TaskAssignRequest {
    private String title;
    private String description;
    private TaskPriority priority;
    private LocalDate dueDate;
}
