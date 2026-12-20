package TaskManagement.Service;

import TaskManagement.Dtos.ResponseDto.ResponseUser;
import TaskManagement.Entity.AuthUser;
import TaskManagement.Entity.Role;
import TaskManagement.Entity.User;
import TaskManagement.Exception.DuplicateResourceException;
import TaskManagement.Exception.UserNotFoundExcepton;
import TaskManagement.Repository.AuthRepository;
import TaskManagement.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {

    @Autowired
    private PasswordEncoder passwordEncoder;

    private UserRepository userRepository;
    private final AuthRepository authRepository;

    public UserService(UserRepository userRepository, AuthRepository authRepository){
        this.userRepository=userRepository;
        this.authRepository=authRepository;
    }

    public ResponseUser mapToDto(User user){
        ResponseUser res=new ResponseUser();
        res.setId(user.getId());
        res.setName(user.getName());
        res.setEmail(user.getEmail());
        res.setAddress(user.getAddress());
        res.setAge(user.getAge());

        // Populate linked AuthUser details so Admin can see account info and authUserId
        if(user.getAuthUser() != null){
            res.setAuthUserId(user.getAuthUser().getId());
            res.setUsername(user.getAuthUser().getUsername());
            res.setRoles(
                    user.getAuthUser().getRoles().stream()
                            .map(Role::getName)
                            .toList()
            );
            res.setProfileCompleted(true);
        } else {
            res.setProfileCompleted(false);
        }
        return res;
    }

    @Transactional
    public String AddUser(User user){
        // Link the new User profile to the currently logged-in AuthUser from JWT
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        if(userRepository.existsByAuthUserUsername(username)){
            throw new DuplicateResourceException("Profile already completed for user: " + username);
        }

        AuthUser authUser = authRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundExcepton("Auth User Not Found."));

        user.setAuthUser(authUser);
        userRepository.save(user);
        return "User Added Succesfully.";
    }

    // Update only the currently logged-in user's own profile
    @Transactional
    public ResponseUser updateMyProfile(User updatedData){
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User existing = userRepository.findByAuthUserUsername(username)
                .orElseThrow(() -> new UserNotFoundExcepton("Profile Not Found. Please complete your profile first."));

        existing.setName(updatedData.getName());
        existing.setEmail(updatedData.getEmail());
        existing.setAddress(updatedData.getAddress());
        existing.setAge(updatedData.getAge());
        User savedUser = userRepository.save(existing);
        return mapToDto(savedUser);
    }

    public ResponseUser getUserById(Long id){
        User res=userRepository.findById(id)
                .orElseThrow(()->new UserNotFoundExcepton("User Not Found."));
        return mapToDto(res);
    }

    public ResponseUser getUserByEmail(String email){
        User res=userRepository.findByEmail(email).orElseThrow(()->
                new UserNotFoundExcepton("User Not Found.."));
        return mapToDto(res);
    }

    public ResponseUser getByName(String name){
        User user=userRepository.findByname(name).orElseThrow(()->
                new UserNotFoundExcepton("User Not Found.."));
        return mapToDto(user);
    }

    @Transactional(readOnly = true)
    public List<ResponseUser> getAllUsers(){
        List<User> res=userRepository.findAll();
        List<ResponseUser>  list=new ArrayList<>();

        for(User users : res){
            ResponseUser response=mapToDto(users);
            list.add(response);
        }
        return list;
    }

    public ResponseUser updateUserById(Long id, User user){
        User res=userRepository.findById(id).orElseThrow(()->
                new UserNotFoundExcepton("User Not Found."));

        res.setName(user.getName());
        res.setEmail(user.getEmail());
        res.setAddress(user.getAddress());
        res.setAge(user.getAge());
        User savedUser=userRepository.save(res);
        return mapToDto(savedUser);
    }

    public ResponseUser updateByEmail(String email, User user){
        User res=userRepository.findByEmail(email).orElseThrow(()->
                new UserNotFoundExcepton("User Not Found."));

        res.setName(user.getName());
        res.setEmail(user.getEmail());
        res.setAddress(user.getAddress());
        res.setAge(user.getAge());
        User savedUser=userRepository.save(res);
        return mapToDto(savedUser);
    }

    public String deleteUserBtId(Long id){
        User user=userRepository.findById(id).orElseThrow(()->
                new UserNotFoundExcepton("User Not Found."));
        userRepository.delete(user);
        return "User Deleted Successfully.";
    }

    public String deleteUSerByEmail(String email){
        User user=userRepository.findByEmail(email).orElseThrow(()->
                new UserNotFoundExcepton("User Not Found."));
        userRepository.delete(user);
        return "User Deleted Succesfully.";
    }
}
