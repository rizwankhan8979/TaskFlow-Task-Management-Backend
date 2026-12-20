package TaskManagement.Service;

import TaskManagement.Dtos.RequestDto.TaskAssignRequest;
import TaskManagement.Dtos.RequestDto.TaskStatusUpdateRequest;
import TaskManagement.Dtos.ResponseDto.TaskResponse;
import TaskManagement.Dtos.ResponseDto.TaskSummaryResponse;
import TaskManagement.Entity.AuthUser;
import TaskManagement.Entity.Task;
import TaskManagement.Entity.User;
import TaskManagement.Enum.TaskPriority;
import TaskManagement.Enum.TaskStatus;
import TaskManagement.Exception.TaskNotFoundException;
import TaskManagement.Exception.UserNotFoundExcepton;
import TaskManagement.Repository.AuthRepository;
import TaskManagement.Repository.TaskRepository;
import TaskManagement.Repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final AuthRepository authRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository,
                       AuthRepository authRepository,
                       UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.authRepository = authRepository;
        this.userRepository = userRepository;
    }

    // Admin assigns a new task to a registered AuthUser by userId
    @Transactional
    public TaskResponse assignTask(Long userId, TaskAssignRequest request) {
        if (request == null || request.getTitle() == null || request.getTitle().isBlank()) {
            throw new IllegalArgumentException("Task title must not be empty.");
        }

        String adminUsername = getCurrentAuthentication().getName();

        AuthUser assignedUser = authRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundExcepton("Target user not found with id: " + userId));

        if (assignedUser.getUsername().equals(adminUsername)) {
            throw new IllegalArgumentException("Admin cannot assign a task to themselves.");
        }

        AuthUser assignedBy = authRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new UserNotFoundExcepton("Admin user not found."));

        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority() != null ? request.getPriority() : TaskPriority.MEDIUM);
        task.setDueDate(request.getDueDate());
        task.setStatus(TaskStatus.PENDING);
        task.setAssignedUser(assignedUser);
        task.setAssignedBy(assignedBy);

        Task savedTask = taskRepository.save(task);
        return mapToResponse(savedTask);
    }

    // Logged-in user fetches only their own assigned tasks (with optional status filter)
    @Transactional(readOnly = true)
    public List<TaskResponse> getMyTasks(TaskStatus status) {
        String username = getCurrentAuthentication().getName();

        List<Task> tasks = (status != null)
                ? taskRepository.findByAssignedUserUsernameAndStatus(username, status)
                : taskRepository.findByAssignedUserUsername(username);

        return tasks.stream().map(this::mapToResponse).toList();
    }

    // Assigned user (or Admin) updates the workflow status of a task
    @Transactional
    public TaskResponse updateTaskStatus(Long taskId, TaskStatusUpdateRequest request) {
        if (request == null || request.getStatus() == null) {
            throw new IllegalArgumentException("Task status must not be null.");
        }

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + taskId));

        Authentication auth = getCurrentAuthentication();
        String currentUsername = auth.getName();
        boolean isOwner = task.getAssignedUser().getUsername().equals(currentUsername);

        if (!isOwner && !isAdmin(auth)) {
            throw new AccessDeniedException("You are not allowed to update another user's task.");
        }

        task.setStatus(request.getStatus());
        Task updatedTask = taskRepository.save(task);
        return mapToResponse(updatedTask);
    }

    // Admin views all tasks across all users, optionally filtered by userId and/or status
    @Transactional(readOnly = true)
    public List<TaskResponse> getAllTasks(Long userId, TaskStatus status) {
        List<Task> tasks;
        if (userId != null && status != null) {
            tasks = taskRepository.findByAssignedUserIdAndStatus(userId, status);
        } else if (userId != null) {
            tasks = taskRepository.findByAssignedUserId(userId);
        } else if (status != null) {
            tasks = taskRepository.findByStatus(status);
        } else {
            tasks = taskRepository.findAll();
        }

        return tasks.stream().map(this::mapToResponse).toList();
    }

    // Dashboard summary counts: global for Admin, personal for normal User
    @Transactional(readOnly = true)
    public TaskSummaryResponse getTaskSummary() {
        Authentication auth = getCurrentAuthentication();

        if (isAdmin(auth)) {
            return new TaskSummaryResponse(
                    taskRepository.count(),
                    taskRepository.countByStatus(TaskStatus.PENDING),
                    taskRepository.countByStatus(TaskStatus.IN_PROGRESS),
                    taskRepository.countByStatus(TaskStatus.DONE)
            );
        }

        String username = auth.getName();
        return new TaskSummaryResponse(
                taskRepository.countByAssignedUserUsername(username),
                taskRepository.countByAssignedUserUsernameAndStatus(username, TaskStatus.PENDING),
                taskRepository.countByAssignedUserUsernameAndStatus(username, TaskStatus.IN_PROGRESS),
                taskRepository.countByAssignedUserUsernameAndStatus(username, TaskStatus.DONE)
        );
    }

    private Authentication getCurrentAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    private boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    private TaskResponse mapToResponse(Task task) {
        TaskResponse response = new TaskResponse();
        response.setId(task.getId());
        response.setTitle(task.getTitle());
        response.setDescription(task.getDescription());
        response.setStatus(task.getStatus());
        response.setPriority(task.getPriority());
        response.setDueDate(task.getDueDate());
        response.setCreatedAt(task.getCreatedAt());
        response.setAssignedUserId(task.getAssignedUser().getId());
        response.setAssignedUsername(task.getAssignedUser().getUsername());
        response.setAssignedName(resolveDisplayName(task.getAssignedUser()));
        response.setAssignedByUsername(task.getAssignedBy() != null ? task.getAssignedBy().getUsername() : null);
        response.setAssignedByName(resolveDisplayName(task.getAssignedBy()));
        return response;
    }

    // Profile complete ho to User ka full name return karo, warna username fallback
    private String resolveDisplayName(AuthUser authUser) {
        if (authUser == null) {
            return null;
        }
        return userRepository.findByAuthUserUsername(authUser.getUsername())
                .map(User::getName)
                .filter(name -> name != null && !name.isBlank())
                .orElse(authUser.getUsername());
    }
}
