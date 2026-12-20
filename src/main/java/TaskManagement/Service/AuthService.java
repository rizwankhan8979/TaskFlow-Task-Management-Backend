package TaskManagement.Service;

import TaskManagement.Dtos.RequestDto.AdminRegisterReq;
import TaskManagement.Dtos.RequestDto.LoginReq;
import TaskManagement.Dtos.RequestDto.RegisterReqDto;
import TaskManagement.Dtos.ResponseDto.ResponseUser;
import TaskManagement.Entity.AuthUser;
import TaskManagement.Entity.Role;
import TaskManagement.Entity.User;
import TaskManagement.Exception.DuplicateResourceException;
import TaskManagement.Exception.InvalidAdminKeyException;
import TaskManagement.Exception.RoleNotFoundException;
import TaskManagement.Exception.UserNotFoundExcepton;
import TaskManagement.Repository.AuthRepository;
import TaskManagement.Repository.RoleRepository;
import TaskManagement.Repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;

@Service
public class AuthService {

    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthRepository authRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;

    private final String adminKey;

    public AuthService(RoleRepository roleRepository, PasswordEncoder passwordEncoder,
                       AuthRepository authRepository, AuthenticationManager authenticationManager
    , @Value("${app.security.admin-key}") String adminKey, JwtService jwtService,
                       UserRepository userRepository){
        this.roleRepository=roleRepository;
        this.passwordEncoder=passwordEncoder;
        this.authRepository=authRepository;
        this.authenticationManager=authenticationManager;
        this.adminKey=adminKey;
        this.jwtService=jwtService;
        this.userRepository=userRepository;
    }


    @Transactional
    public String registerUser(RegisterReqDto request){

        Optional<AuthUser> user=authRepository.findByUsername(request.getUsername());
        if(user.isPresent()){
            throw new DuplicateResourceException("User Already Exists");
        }

        Role role=roleRepository.findByName("ROLE_USER").orElseThrow(()->
                new RoleNotFoundException("Role Not Found.."));

        String password=passwordEncoder.encode(request.getPassword());

        AuthUser authUser=new AuthUser();
        authUser.setUsername(request.getUsername());
        authUser.setPassword(password);
        authUser.setRoles(Set.of(role));
        authRepository.save(authUser);

        return "User Registerd Successfully.";

    }

    @Transactional
    public  String RegisterAdmin(AdminRegisterReq req){
        if(req.getSecretKey() == null || !req.getSecretKey().equals(adminKey)){
            throw new InvalidAdminKeyException("Invalid Admin Secret Key..");
        }

        Optional<AuthUser> user=authRepository.findByUsername(req.getUsername());
        if(user.isPresent()){
            throw new DuplicateResourceException("User Already Exists..");
        }

        Role role=roleRepository.findByName("ROLE_ADMIN").orElseThrow(()->
                new RoleNotFoundException("Role Not Found..")
        );

        String password=passwordEncoder.encode(req.getPassword());

        AuthUser res=new AuthUser();
        res.setUsername(req.getUsername());
        res.setPassword(password);
        res.setRoles(Set.of(role));
        authRepository.save(res);
        return "Admin User Regitered Succesfully";

    }

    @Transactional
    public String LoginUser(LoginReq request){

        Authentication authentication=authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        UserDetails principal=(UserDetails) authentication.getPrincipal();
        String token=jwtService.generateToken(principal);

//        String username=authentication.getName();
//        Collection<? extends GrantedAuthority> role=authentication.getAuthorities();
//        System.out.println("Logged Username : "+username);
//        System.out.println("Logged User Role : "+role);
//        System.out.println("Authenticated  : "+authentication.isAuthenticated());
        return "Login Successfully Your Generated Token is "+token;

    }

    public ResponseUser getProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        AuthUser authUser = authRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundExcepton("User Not Found.."));

        ResponseUser response = new ResponseUser();
        response.setAuthUserId(authUser.getId());
        response.setUsername(authUser.getUsername());
        response.setRoles(
                authUser.getRoles().stream()
                        .map(Role::getName)
                        .toList()
        );

        Optional<User> userOpt = userRepository.findByAuthUserUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            response.setId(user.getId());
            response.setName(user.getName());
            response.setEmail(user.getEmail());
            response.setAddress(user.getAddress());
            response.setAge(user.getAge());
            response.setProfileCompleted(true);
        } else {
            response.setProfileCompleted(false);
        }

        return response;
    }
}
