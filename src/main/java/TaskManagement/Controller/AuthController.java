package TaskManagement.Controller;

import TaskManagement.Dtos.RequestDto.AdminRegisterReq;
import TaskManagement.Dtos.RequestDto.LoginReq;
import TaskManagement.Dtos.RequestDto.RegisterReqDto;
import TaskManagement.Dtos.ResponseDto.ResponseUser;
import TaskManagement.Service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService){
        this.authService=authService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody RegisterReqDto reqDto){
        String res=authService.registerUser(reqDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }


    @PostMapping("/adminregister")
    public ResponseEntity<String> registerAdmin(@RequestBody AdminRegisterReq req){
        String res=authService.RegisterAdmin(req);
        return ResponseEntity.
                status(HttpStatus.CREATED)
                .body(res);
    }


    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginReq loginReq){
        String res=authService.LoginUser(loginReq);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/profile")
    public ResponseEntity<ResponseUser> getCurrentLoggedUser(){
        return ResponseEntity.ok(authService.getProfile());
    }
}
