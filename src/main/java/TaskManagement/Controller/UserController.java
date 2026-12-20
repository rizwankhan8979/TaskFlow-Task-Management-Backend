package TaskManagement.Controller;

import TaskManagement.Dtos.ResponseDto.ResponseUser;
import TaskManagement.Entity.User;
import TaskManagement.Service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    private UserService userService;

    public UserController(UserService userService){
        this.userService=userService;
    }

    @PostMapping("/add")
    public ResponseEntity<String> addUser(@RequestBody User user){
        String res=userService.AddUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }

    // Logged-in user updates their own linked profile
    @PutMapping("/my-profile")
    public ResponseEntity<ResponseUser> updateMyProfile(@RequestBody User user){
        ResponseUser res=userService.updateMyProfile(user);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<ResponseUser> getById(@PathVariable Long id){
        ResponseUser res=userService.getUserById(id);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/getbyemail/{email}")
    public ResponseEntity<ResponseUser> getByEmail(@PathVariable String email){
        ResponseUser res=userService.getUserByEmail(email);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/getbyname/{name}")
    public ResponseEntity<ResponseUser> getByName(@PathVariable String name){
        ResponseUser res=userService.getByName(name);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/getAll")
    public ResponseEntity<List<ResponseUser>> getAllUser(){
        List<ResponseUser> list=userService.getAllUsers();
        return ResponseEntity.ok(list);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ResponseUser> updateUSerById(@PathVariable Long id,
                                                       @RequestBody User user){
        ResponseUser res=userService.updateUserById(id, user);
        return ResponseEntity.ok(res);
    }

    @PutMapping("/updatebyemail/{email}")
    public ResponseEntity<ResponseUser> updateByEmail(@PathVariable String email,
                                                      @RequestBody User user){
        ResponseUser res=userService.updateByEmail(email, user);
        return ResponseEntity.ok(res);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteById(@PathVariable Long id){
        String res=userService.deleteUserBtId(id);
        return ResponseEntity.ok(res);
  }

  @DeleteMapping("/deletebyemail/{email}")
  public ResponseEntity<String> deleteByEmail(@PathVariable String email){
        String res=userService.deleteUSerByEmail(email);
        System.out.println("Hello Rizwan Khan");
        return ResponseEntity.ok(res);

  }

  @GetMapping("/hello")
  public String getSomeData(){
        return "Hello Calculate New PR Here : Hello Rizwan Khan  Ji";

  }

}
