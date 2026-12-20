package TaskManagement.Dtos.ResponseDto;

import TaskManagement.Enum.TaskPriority;
import TaskManagement.Enum.TaskStatus;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@JsonPropertyOrder({"id", "title", "description", "status", "priority", "dueDate", "createdAt",
        "assignedUserId", "assignedUsername", "assignedName", "assignedByUsername", "assignedByName"
})
public class TaskResponse {
    private Long id;
    private String title;
    private String description;
    private TaskStatus status;
    private TaskPriority priority;
    private LocalDate dueDate;
    private LocalDateTime createdAt;
    private Long assignedUserId;
    private String assignedUsername;
    private String assignedName;
    private String assignedByUsername;
    private String assignedByName;
}
