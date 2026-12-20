package TaskManagement.SecurityConfiguration;

import TaskManagement.Entity.AuthUser;
import TaskManagement.Repository.AuthRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final AuthRepository authRepository;

    public CustomUserDetailsService(AuthRepository authRepository){
        this.authRepository=authRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

       AuthUser user=authRepository.findByUsername(username).orElseThrow(()->
               new UsernameNotFoundException("User Not Found.."));

       return new CustomUserDetails(user);

    }
}
