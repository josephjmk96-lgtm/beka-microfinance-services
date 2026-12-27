package tz.beka.web;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller @RequestMapping("/borrowers")
public class BorrowerController {
 private final JdbcTemplate db; public BorrowerController(JdbcTemplate db){this.db=db;}
 @GetMapping public String list(@RequestParam(defaultValue="") String q,Model m){m.addAttribute("q",q);m.addAttribute("borrowers",db.queryForList("SELECT * FROM borrowers WHERE lower(full_name) LIKE lower(?) OR phone LIKE ? OR borrower_id LIKE ? ORDER BY id DESC","%"+q+"%","%"+q+"%","%"+q+"%"));return "borrowers";}
 @PostMapping public String create(@RequestParam String fullName,@RequestParam String phone,@RequestParam(required=false) String email,@RequestParam(required=false) String nationalId,@RequestParam(required=false) String address,@RequestParam(required=false) String occupation,RedirectAttributes flash){
  String id="BRW-"+UUID.randomUUID().toString().substring(0,8).toUpperCase();
  db.update("INSERT INTO borrowers(borrower_id,full_name,phone,email,national_id,address,occupation) VALUES(?,?,?,?,?,?,?)",id,fullName.trim(),phone.trim(),email,nationalId,address,occupation);
  db.update("INSERT INTO audit_logs(action,entity_type,entity_id,actor) VALUES('BORROWER_CREATED','BORROWER',?,'OWNER')",id);
  flash.addFlashAttribute("success","Borrower registered successfully.");return "redirect:/borrowers";
 }
}