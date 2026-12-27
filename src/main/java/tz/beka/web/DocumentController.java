package tz.beka.web;
import java.io.InputStream;import java.util.UUID;import java.util.Set;
import org.apache.tika.Tika;import org.springframework.beans.factory.ObjectProvider;import org.springframework.beans.factory.annotation.Value;import org.springframework.http.*;import org.springframework.jdbc.core.JdbcTemplate;import org.springframework.stereotype.Controller;import org.springframework.ui.Model;import org.springframework.util.StringUtils;import org.springframework.web.bind.annotation.*;import org.springframework.web.multipart.MultipartFile;import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import software.amazon.awssdk.core.sync.RequestBody;import software.amazon.awssdk.services.s3.S3Client;import software.amazon.awssdk.services.s3.model.*;
@Controller @RequestMapping("/documents") public class DocumentController{
 private final JdbcTemplate db;private final S3Client s3;private final Tika tika=new Tika();private final String bucket;
 public DocumentController(JdbcTemplate db,ObjectProvider<S3Client> provider,@Value("${beka.storage.bucket}") String bucket){this.db=db;this.s3=provider.getIfAvailable();this.bucket=bucket;}
 @GetMapping public String list(Model m){m.addAttribute("documents",db.queryForList("SELECT d.*,b.full_name AS borrower_name,g.full_name AS guarantor_name,c.description AS collateral_name FROM documents d LEFT JOIN borrowers b ON b.id=d.borrower_id LEFT JOIN guarantors g ON g.id=d.guarantor_id LEFT JOIN collaterals c ON c.id=d.collateral_id ORDER BY d.id DESC"));m.addAttribute("borrowers",db.queryForList("SELECT id,borrower_id,full_name FROM borrowers ORDER BY full_name"));m.addAttribute("guarantors",db.queryForList("SELECT id,guarantor_id,full_name FROM guarantors ORDER BY full_name"));m.addAttribute("collaterals",db.queryForList("SELECT id,description,borrower_id FROM collaterals ORDER BY id DESC"));return "documents";}
 @PostMapping public String upload(@RequestParam String documentType,@RequestParam(required=false) Long borrowerId,@RequestParam(required=false) Long guarantorId,@RequestParam(required=false) Long collateralId,@RequestParam MultipartFile file,RedirectAttributes f)throws Exception{
  if(s3==null)throw new IllegalStateException("Neon private storage is not configured.");
  if(file.isEmpty()||file.getSize()>5*1024*1024){f.addFlashAttribute("error","Choose an image up to 5 MB.");return "redirect:/documents";}
  String mime;try(InputStream sniff=file.getInputStream()){mime=tika.detect(sniff);}if(!Set.of("image/jpeg","image/png","image/webp").contains(mime)){f.addFlashAttribute("error","Only genuine JPEG, PNG or WebP images are accepted.");return "redirect:/documents";}
  if(!Set.of("BORROWER_PASSPORT","BORROWER_FULL_PHOTO","GUARANTOR_PASSPORT","GUARANTOR_FULL_PHOTO","COLLATERAL_PHOTO").contains(documentType)){f.addFlashAttribute("error","Invalid image category.");return "redirect:/documents";}
  if(documentType.startsWith("BORROWER_")&&(borrowerId==null||db.queryForObject("SELECT count(*) FROM borrowers WHERE id=?",Integer.class,borrowerId)==0)){f.addFlashAttribute("error","Select a valid borrower.");return "redirect:/documents";}
  if(documentType.startsWith("GUARANTOR_")&&(guarantorId==null||db.queryForObject("SELECT count(*) FROM guarantors WHERE id=?",Integer.class,guarantorId)==0)){f.addFlashAttribute("error","Select a valid guarantor.");return "redirect:/documents";}
  if(documentType.equals("COLLATERAL_PHOTO")&&(collateralId==null||db.queryForObject("SELECT count(*) FROM collaterals WHERE id=?",Integer.class,collateralId)==0)){f.addFlashAttribute("error","Select a registered collateral asset.");return "redirect:/documents";}
  String owner=documentType.startsWith("GUARANTOR_")?"guarantor-"+guarantorId:documentType.equals("COLLATERAL_PHOTO")?"collateral-"+collateralId:"borrower-"+borrowerId;
  String key="private/"+owner+"/"+documentType.toLowerCase()+"/"+UUID.randomUUID();
  try(InputStream in=file.getInputStream()){s3.putObject(PutObjectRequest.builder().bucket(bucket).key(key).contentType(mime).build(),RequestBody.fromInputStream(in,file.getSize()));}
  db.update("INSERT INTO documents(document_type,borrower_id,guarantor_id,collateral_id,object_key,original_name,mime_type,size_bytes) VALUES(?,?,?,?,?,?,?,?)",documentType,borrowerId,guarantorId,collateralId,key,StringUtils.cleanPath(file.getOriginalFilename()==null?"upload":file.getOriginalFilename()),mime,file.getSize());
  f.addFlashAttribute("success","Private image uploaded and linked to its person or asset.");return "redirect:/documents";
 }
 @GetMapping("/{id}/view") public ResponseEntity<byte[]> view(@PathVariable long id)throws Exception{
  var row=db.queryForMap("SELECT object_key,mime_type FROM documents WHERE id=?",id);
  if(s3==null)throw new IllegalStateException("Private storage is not configured.");
  var obj=s3.getObject(GetObjectRequest.builder().bucket(bucket).key((String)row.get("object_key")).build());
  byte[] bytes=obj.readAllBytes();return ResponseEntity.ok().cacheControl(CacheControl.noStore()).header(HttpHeaders.CONTENT_DISPOSITION,"inline").contentType(MediaType.parseMediaType((String)row.get("mime_type"))).body(bytes);
 }
}