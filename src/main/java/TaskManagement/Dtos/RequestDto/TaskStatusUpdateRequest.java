package TaskManagement.Dtos.RequestDto;

import TaskManagement.Enum.TaskStatus;
import lombok.Data;

@Data
public class TaskStatusUpdateRequest {
    private TaskStatus status;
}
