package tz.beka.web;
import java.math.BigDecimal;import java.util.UUID;import java.util.Set;import java.math.RoundingMode;
import org.springframework.jdbc.core.JdbcTemplate;import org.springframework.stereotype.Controller;import org.springframework.ui.Model;import org.springframework.web.bind.annotation.*;import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller @RequestMapping("/loans") public class LoanController{
 private final JdbcTemplate db;public LoanController(JdbcTemplate db){this.db=db;}
 @GetMapping public String list(Model m){m.addAttribute("loans",db.queryForList("SELECT l.*,b.full_name,b.borrower_id FROM loans l JOIN borrowers b ON b.id=l.borrower_id ORDER BY l.id DESC"));m.addAttribute("borrowers",db.queryForList("SELECT id,borrower_id,full_name FROM borrowers ORDER BY full_name"));return "loans";}
 @PostMapping public String create(@RequestParam long borrowerId,@RequestParam BigDecimal principal,@RequestParam BigDecimal interestRate,@RequestParam int termMonths,@RequestParam(defaultValue="FLAT") String interestType,@RequestParam(required=false) String purpose,RedirectAttributes f){
  if(principal.signum()<=0||interestRate.signum()<0||termMonths<1||termMonths>120||!Set.of("FLAT","REDUCING").contains(interestType)){f.addFlashAttribute("error","Check principal, interest and term values.");return "redirect:/loans";}
  BigDecimal total=interestType.equals("FLAT")?principal.multiply(BigDecimal.ONE.add(interestRate.divide(new BigDecimal("100"),8,RoundingMode.HALF_UP).multiply(new BigDecimal(termMonths)).divide(new BigDecimal("12"),8,RoundingMode.HALF_UP))):principal.multiply(BigDecimal.ONE.add(interestRate.divide(new BigDecimal("1200"),8,RoundingMode.HALF_UP))).pow(termMonths);
  String no="LON-"+UUID.randomUUID().toString().substring(0,8).toUpperCase();
  db.update("INSERT INTO loans(loan_number,borrower_id,principal,interest_rate,interest_type,term_months,total_due,purpose) VALUES(?,?,?,?,?,?,?,?)",no,borrowerId,principal,interestRate,interestType,termMonths,total,purpose);
  db.update("INSERT INTO audit_logs(action,entity_type,entity_id,actor) VALUES('LOAN_CREATED','LOAN',?,'OWNER')",no);f.addFlashAttribute("success","Loan application recorded.");return "redirect:/loans";
 }
 @PostMapping("/{id}/status") public String status(@PathVariable long id,@RequestParam String status,RedirectAttributes f){if(!Set.of("PENDING","APPROVED","REJECTED","DISBURSED","COMPLETED","DEFAULTED").contains(status)){f.addFlashAttribute("error","Invalid loan status.");return "redirect:/loans";}db.update("UPDATE loans SET status=? WHERE id=?",status,id);return "redirect:/loans";}
}