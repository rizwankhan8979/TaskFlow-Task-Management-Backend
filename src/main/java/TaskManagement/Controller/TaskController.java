package TaskManagement.Controller;

import TaskManagement.Dtos.RequestDto.TaskAssignRequest;
import TaskManagement.Dtos.RequestDto.TaskStatusUpdateRequest;
import TaskManagement.Dtos.ResponseDto.TaskResponse;
import TaskManagement.Dtos.ResponseDto.TaskSummaryResponse;
import TaskManagement.Enum.TaskStatus;
import TaskManagement.Service.TaskService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }


    @PostMapping("/assign/{userId}")
    public ResponseEntity<TaskResponse> assignTask(
            @PathVariable Long userId,
            @RequestBody TaskAssignRequest request) {
        TaskResponse response = taskService.assignTask(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/my")
    public ResponseEntity<List<TaskResponse>> getMyTasks(
            @RequestParam(required = false) TaskStatus status) {
        return ResponseEntity.ok(taskService.getMyTasks(status));
    }


    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskResponse> updateTaskStatus(
            @PathVariable Long id,
            @RequestBody TaskStatusUpdateRequest request) {
        return ResponseEntity.ok(taskService.updateTaskStatus(id, request));
    }


    @GetMapping("/all")
    public ResponseEntity<List<TaskResponse>> getAllTasks(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) TaskStatus status) {
        return ResponseEntity.ok(taskService.getAllTasks(userId, status));
    }

    @GetMapping("/summary")
    public ResponseEntity<TaskSummaryResponse> getTaskSummary() {
        return ResponseEntity.ok(taskService.getTaskSummary());
    }
}
