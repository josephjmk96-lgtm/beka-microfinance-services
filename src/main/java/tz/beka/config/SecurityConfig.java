package tz.beka.config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
@Configuration
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder(12);}
 @Bean UserDetailsService ownerDetails(@Value("${beka.owner.username}") String username,@Value("${beka.owner.password}") String password,PasswordEncoder encoder){
  if(password==null||password.length()<12) throw new IllegalStateException("Set BEKA_OWNER_PASSWORD to a strong password of at least 12 characters.");
  return new InMemoryUserDetailsManager(User.withUsername(username).password(encoder.encode(password)).roles("OWNER").build());
 }
 @Bean SecurityFilterChain security(HttpSecurity http)throws Exception{
  return http.authorizeHttpRequests(a->a.requestMatchers("/login","/css/**","/actuator/health").permitAll().anyRequest().hasRole("OWNER"))
   .formLogin(f->f.loginPage("/login").defaultSuccessUrl("/",true).permitAll())
   .logout(l->l.logoutUrl("/logout").logoutSuccessUrl("/login?logout").invalidateHttpSession(true).deleteCookies("JSESSIONID"))
   .sessionManagement(s->s.sessionFixation(f->f.migrateSession()).maximumSessions(1))
   .headers(h->h.frameOptions(f->f.deny()).contentTypeOptions(c->{}).httpStrictTransportSecurity(x->x.includeSubDomains(true).maxAgeInSeconds(31536000))).build();
 }
}