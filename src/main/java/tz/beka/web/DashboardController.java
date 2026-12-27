package tz.beka.web;
import java.math.BigDecimal;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
@Controller public class DashboardController {
 private final JdbcTemplate db; public DashboardController(JdbcTemplate db){this.db=db;}
 @GetMapping("/") public String dashboard(Model m){
  m.addAttribute("borrowers",db.queryForObject("SELECT count(*) FROM borrowers",Long.class));
  m.addAttribute("loans",db.queryForObject("SELECT count(*) FROM loans",Long.class));
  m.addAttribute("activeLoans",db.queryForObject("SELECT count(*) FROM loans WHERE status IN ('APPROVED','DISBURSED')",Long.class));
  m.addAttribute("repaid",db.queryForObject("SELECT COALESCE(sum(amount),0) FROM repayments", BigDecimal.class));
  m.addAttribute("recent",db.queryForList("SELECT borrower_id,full_name,phone,created_at FROM borrowers ORDER BY id DESC LIMIT 8"));
  return "dashboard";
 }
}