package TaskManagement.Repository;

import TaskManagement.Entity.Task;
import TaskManagement.Enum.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByAssignedUserUsername(String username);
    List<Task> findByAssignedUserUsernameAndStatus(String username, TaskStatus status);
    List<Task> findByAssignedUserId(Long userId);
    List<Task> findByStatus(TaskStatus status);
    List<Task> findByAssignedUserIdAndStatus(Long userId, TaskStatus status);
    long countByStatus(TaskStatus status);
    long countByAssignedUserUsername(String username);
    long countByAssignedUserUsernameAndStatus(String username, TaskStatus status);
}
