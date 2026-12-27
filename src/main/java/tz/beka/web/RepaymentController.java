package tz.beka.web;
import java.math.BigDecimal;import java.util.UUID;import java.util.Set;import org.springframework.jdbc.core.JdbcTemplate;import org.springframework.stereotype.Controller;import org.springframework.ui.Model;import org.springframework.web.bind.annotation.*;import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller @RequestMapping("/repayments") public class RepaymentController{
 private final JdbcTemplate db;public RepaymentController(JdbcTemplate db){this.db=db;}
 @GetMapping public String list(Model m){m.addAttribute("repayments",db.queryForList("SELECT r.*,l.loan_number,b.full_name FROM repayments r JOIN loans l ON l.id=r.loan_id JOIN borrowers b ON b.id=l.borrower_id ORDER BY r.id DESC"));m.addAttribute("loans",db.queryForList("SELECT l.id,l.loan_number,b.full_name FROM loans l JOIN borrowers b ON b.id=l.borrower_id WHERE l.status IN ('APPROVED','DISBURSED') ORDER BY l.id DESC"));return "repayments";}
 @PostMapping public String add(@RequestParam long loanId,@RequestParam BigDecimal amount,@RequestParam String method,@RequestParam(required=false) String reference,RedirectAttributes f){
  if(amount.signum()<=0||!Set.of("CASH","BANK","MOBILE_MONEY").contains(method)){f.addFlashAttribute("error","Invalid repayment details.");return "redirect:/repayments";}
  var rows=db.queryForList("SELECT l.total_due,l.status,COALESCE(SUM(r.amount),0) AS paid FROM loans l LEFT JOIN repayments r ON r.loan_id=l.id WHERE l.id=? GROUP BY l.id",loanId);
  if(rows.isEmpty()){f.addFlashAttribute("error","Loan not found.");return "redirect:/repayments";}
  var row=rows.get(0);String status=(String)row.get("status");BigDecimal total=(BigDecimal)row.get("total_due");BigDecimal paid=(BigDecimal)row.get("paid");BigDecimal outstanding=total.subtract(paid);
  if(!Set.of("APPROVED","DISBURSED").contains(status)){f.addFlashAttribute("error","Only approved or disbursed loans can receive payments.");return "redirect:/repayments";}
  if(amount.compareTo(outstanding)>0){f.addFlashAttribute("error","Payment exceeds the outstanding balance of TZS "+outstanding+".");return "redirect:/repayments";}
  String receipt="RCT-"+UUID.randomUUID().toString().substring(0,8).toUpperCase();
  db.update("INSERT INTO repayments(receipt_number,loan_id,amount,method,reference) VALUES(?,?,?,?,?)",receipt,loanId,amount,method,reference);
  db.update("INSERT INTO audit_logs(action,entity_type,entity_id,actor) VALUES('REPAYMENT_RECEIVED','REPAYMENT',?,'OWNER')",receipt);
  if(paid.add(amount).compareTo(total)>=0)db.update("UPDATE loans SET status='COMPLETED' WHERE id=?",loanId);
  f.addFlashAttribute("success","Payment saved. Receipt: "+receipt);return "redirect:/repayments";
 }
}