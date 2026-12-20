package TaskManagement.Dtos.ResponseDto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonPropertyOrder({"totalTasks", "pendingCount", "inProgressCount", "doneCount"})
public class TaskSummaryResponse {
    private long totalTasks;
    private long pendingCount;
    private long inProgressCount;
    private long doneCount;
}
