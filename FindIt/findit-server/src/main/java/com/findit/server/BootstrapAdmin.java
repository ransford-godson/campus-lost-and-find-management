package com.findit.server;
import org.springframework.boot.CommandLineRunner;import org.springframework.context.annotation.Bean;import org.springframework.context.annotation.Configuration;import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
class BootstrapAdmin {
 @Bean CommandLineRunner createAdmin(UserRepository users,PasswordEncoder encoder){
  return args->{String email=System.getenv("FINDIT_ADMIN_EMAIL");String password=System.getenv("FINDIT_ADMIN_PASSWORD");
   if(email!=null&&!email.isBlank()&&password!=null&&password.length()>=12&&users.findByEmail(email.toLowerCase()).isEmpty()){
    AppUser u=new AppUser();u.fullName="FindIt Administrator";u.email=email.toLowerCase();u.passwordHash=encoder.encode(password);u.role="ADMIN";users.save(u);
   }
  };
 }
}
