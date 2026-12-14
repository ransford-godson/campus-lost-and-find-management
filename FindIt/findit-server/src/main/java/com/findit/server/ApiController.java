package com.findit.server;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@RestController
@RequestMapping("/api")
class ApiController {
 private final UserRepository users; private final ItemRepository items; private final ClaimRepository claims;
 private final NotificationRepository notifications; private final PreferenceRepository preferences;
 private final PasswordEncoder encoder; private final JwtService jwt; private final Path uploadPath; private final NotificationService notificationService; private final AuditService audit;
 ApiController(UserRepository users,ItemRepository items,ClaimRepository claims,NotificationRepository notifications,PreferenceRepository preferences,PasswordEncoder encoder,JwtService jwt,NotificationService notificationService,AuditService audit,@Value("${findit.upload-dir}")String dir){
  this.users=users;this.items=items;this.claims=claims;this.notifications=notifications;this.preferences=preferences;this.encoder=encoder;this.jwt=jwt;this.notificationService=notificationService;this.audit=audit;this.uploadPath=Paths.get(dir).toAbsolutePath().normalize();
 }
 record Register(@NotBlank @Size(max=120) String fullName,@NotBlank @Email @Size(max=254) String email,@NotBlank @Size(min=8,max=72) String password){}
 record Login(@NotBlank @Email String email,@NotBlank String password){}
 record ItemInput(@NotBlank @Size(max=180) String title,@NotBlank @Size(max=100) String category,@NotBlank String reportType,@Size(max=3000) String description,@NotBlank @Size(max=240) String location,String eventDate){}
 record ClaimInput(@NotBlank @Size(max=2000) String message){}
 record PreferenceInput(boolean emailEnabled,boolean inAppEnabled){}
 private AppUser current(String email){return users.findByEmail(email).orElseThrow(()->new NoSuchElementException("Account not found"));}
 private Map<String,Object> userView(AppUser u){return Map.of("id",u.id,"fullName",u.fullName,"email",u.email,"role",u.role,"active",u.active);}
 private Map<String,Object> itemView(LostItem i){return Map.ofEntries(Map.entry("id",i.id),Map.entry("title",i.title),Map.entry("category",i.category),Map.entry("reportType",i.reportType),Map.entry("description",Objects.toString(i.description,"")),Map.entry("location",Objects.toString(i.location,"")),Map.entry("status",i.status),Map.entry("owner",i.owner.fullName),Map.entry("createdAt",i.createdAt.toString()),Map.entry("eventDate",Objects.toString(i.eventDate,"")),Map.entry("hasPhoto",i.photoName!=null));}
 private Instant parseEventDate(String value){
  if(value==null||value.isBlank())return null;
  try{return Instant.parse(value);}catch(Exception ignored){}
  try{return java.time.LocalDate.parse(value).atStartOfDay(java.time.ZoneOffset.UTC).toInstant();}
  catch(Exception ex){throw new IllegalArgumentException("Event date must be a valid ISO-8601 date or timestamp");}
 }
 private Map<String,Object> claimView(ItemClaim c){return Map.of("id",c.id,"itemId",c.item.id,"itemTitle",c.item.title,"claimant",c.claimant.fullName,"message",Objects.toString(c.message,""),"status",c.status,"createdAt",c.createdAt.toString());}
 @org.springframework.transaction.annotation.Transactional
 @PostMapping("/auth/register") ResponseEntity<?> register(@Valid @RequestBody Register r){
  if(users.findByEmail(r.email().trim().toLowerCase(Locale.ROOT)).isPresent())return ResponseEntity.badRequest().body(Map.of("error","Email already registered"));
  AppUser u=new AppUser();u.fullName=r.fullName().trim();u.email=r.email().trim().toLowerCase(Locale.ROOT);u.passwordHash=encoder.encode(r.password());u.role="STUDENT";users.save(u);
  NotificationPreference p=new NotificationPreference();p.user=u;preferences.save(p);
  return ResponseEntity.ok(Map.of("token",jwt.issue(u.email,u.role),"user",userView(u)));
 }
 @PostMapping("/auth/login") ResponseEntity<?> login(@Valid @RequestBody Login r){
  AppUser u=users.findByEmail(r.email().trim().toLowerCase(Locale.ROOT)).orElse(null);
  if(u==null||!encoder.matches(r.password(),u.passwordHash)||!u.active)return ResponseEntity.status(401).body(Map.of("error","Invalid email or password or account disabled"));
  return ResponseEntity.ok(Map.of("token",jwt.issue(u.email,u.role),"user",userView(u)));
 }
 @GetMapping("/me") Map<String,Object> me(java.security.Principal p){return userView(current(p.getName()));}
 @PutMapping("/me") Map<String,Object> updateMe(java.security.Principal p,@Valid @RequestBody ProfileInput body){AppUser u=current(p.getName());u.fullName=body.fullName().trim();return userView(users.save(u));}
 record PasswordInput(@NotBlank String currentPassword,@NotBlank @Size(min=8,max=72) String newPassword){}
 record ProfileInput(@NotBlank @Size(max=120) String fullName){}
 @PutMapping("/me/password") ResponseEntity<?> changePassword(java.security.Principal p,@Valid @RequestBody PasswordInput in){
  AppUser u=current(p.getName());if(!encoder.matches(in.currentPassword(),u.passwordHash))return ResponseEntity.status(400).body(Map.of("error","Current password is incorrect"));
  if(in.currentPassword().equals(in.newPassword()))return ResponseEntity.badRequest().body(Map.of("error","Choose a different password"));
  u.passwordHash=encoder.encode(in.newPassword());users.save(u);return ResponseEntity.noContent().build();
 }
 @GetMapping("/items") List<Map<String,Object>> listItems(java.security.Principal p,@RequestParam(required=false)String q,@RequestParam(required=false)String type,@RequestParam(defaultValue="false")boolean mine,@RequestParam(defaultValue="false")boolean includeClosed){
  AppUser actor=current(p.getName());
  return items.findAllByOrderByCreatedAtDesc().stream()
   .filter(i->!mine||i.owner.id.equals(actor.id))
   .filter(i->"OPEN".equals(i.status)||(mine&&i.owner.id.equals(actor.id))||(includeClosed&&actor.role.equals("ADMIN")))
   .filter(i->q==null||q.isBlank()||(i.title+" "+Objects.toString(i.description,"")+" "+i.category+" "+Objects.toString(i.location,"")).toLowerCase().contains(q.toLowerCase()))
   .filter(i->type==null||type.isBlank()||i.reportType.equalsIgnoreCase(type)).map(this::itemView).toList();
 }
 @GetMapping("/items/page") Map<String,Object> listItemsPage(java.security.Principal p,@RequestParam(required=false)String q,@RequestParam(required=false)String type,@RequestParam(defaultValue="false")boolean mine,@RequestParam(defaultValue="false")boolean includeClosed,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){
  AppUser actor=current(p.getName());
  if(page<0)throw new IllegalArgumentException("Page cannot be negative");
  if(size<1||size>100)throw new IllegalArgumentException("Page size must be between 1 and 100");
  String normalizedType=type==null||type.isBlank()?null:type.trim().toUpperCase(Locale.ROOT);
  if(normalizedType!=null&&!List.of("LOST","FOUND").contains(normalizedType))throw new IllegalArgumentException("Type must be LOST or FOUND");
  Page<LostItem> result=items.searchVisible(actor.id,mine,includeClosed,actor.role.equals("ADMIN"),q==null||q.isBlank()?null:q.trim(),normalizedType,PageRequest.of(page,size,Sort.by(Sort.Direction.DESC,"createdAt")));
  return pageView(result.map(this::itemView));
 }
 private Map<String,Object> pageView(Page<?> page){return Map.of("content",page.getContent(),"page",page.getNumber(),"size",page.getSize(),"totalElements",page.getTotalElements(),"totalPages",page.getTotalPages(),"hasNext",page.hasNext(),"hasPrevious",page.hasPrevious());}
 @GetMapping("/items/{id}") Map<String,Object> getItem(java.security.Principal p,@PathVariable Long id){
  LostItem i=items.findById(id).orElseThrow();
  AppUser actor=current(p.getName());
  if(!"OPEN".equals(i.status)&&!i.owner.id.equals(actor.id)&&!actor.role.equals("ADMIN"))throw new org.springframework.security.access.AccessDeniedException("Not authorized");
  return itemView(i);
 }
 @org.springframework.transaction.annotation.Transactional
 @PostMapping("/items") Map<String,Object> createItem(java.security.Principal p,@Valid @RequestBody ItemInput in){
  AppUser u=current(p.getName());String reportType=Objects.toString(in.reportType(),"").toUpperCase();if(!List.of("LOST","FOUND").contains(reportType))throw new IllegalArgumentException("Report type must be LOST or FOUND");LostItem i=new LostItem();i.title=in.title().trim();i.category=in.category().trim();i.reportType=reportType;i.description=in.description();i.location=in.location();i.owner=u;
  i.eventDate=parseEventDate(in.eventDate());
  LostItem saved=items.save(i);audit.record(p.getName(),"ITEM_CREATED","ITEM",saved.id,saved.title);return itemView(saved);
 }
 @org.springframework.transaction.annotation.Transactional
 @PutMapping("/items/{id}") Map<String,Object> updateItem(java.security.Principal p,@PathVariable Long id,@Valid @RequestBody ItemInput in){
  LostItem i=items.findById(id).orElseThrow();if(!i.owner.email.equals(p.getName())&&!current(p.getName()).role.equals("ADMIN"))throw new org.springframework.security.access.AccessDeniedException("Not your report");
  String reportType=Objects.toString(in.reportType(),"").toUpperCase();if(!List.of("LOST","FOUND").contains(reportType))throw new IllegalArgumentException("Report type must be LOST or FOUND");if(!"OPEN".equals(i.status))throw new IllegalArgumentException("Only open reports can be edited");
  i.title=in.title().trim();i.category=in.category().trim();i.reportType=reportType;i.description=in.description();i.location=in.location();i.eventDate=parseEventDate(in.eventDate());LostItem saved=items.save(i);audit.record(p.getName(),"ITEM_UPDATED","ITEM",saved.id,saved.title);return itemView(saved);
 }
 @org.springframework.transaction.annotation.Transactional
 @DeleteMapping("/items/{id}") ResponseEntity<?> deleteItem(java.security.Principal p,@PathVariable Long id){
  LostItem i=items.findById(id).orElseThrow();if(!i.owner.email.equals(p.getName())&&!current(p.getName()).role.equals("ADMIN"))throw new org.springframework.security.access.AccessDeniedException("Not your report");
  if(!"OPEN".equals(i.status))throw new IllegalArgumentException("Only open reports can be closed");
  i.status="CLOSED";items.save(i);audit.record(p.getName(),"ITEM_CLOSED","ITEM",i.id,i.title);for(ItemClaim c:claims.findByItemOwnerEmailOrderByCreatedAtDesc(i.owner.email)){if(c.item.id.equals(i.id)&&"PENDING".equals(c.status)){c.status="REJECTED";claims.save(c);notificationService.send(c.claimant,"The report for "+i.title+" was closed. Your pending claim was cancelled.");}}return ResponseEntity.noContent().build();
 }
 @PostMapping(value="/items/{id}/photo",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) Map<String,String> photo(java.security.Principal p,@PathVariable Long id,@RequestParam("file")MultipartFile file)throws Exception{
  LostItem i=items.findById(id).orElseThrow();if(!i.owner.email.equals(p.getName())&&!current(p.getName()).role.equals("ADMIN"))throw new org.springframework.security.access.AccessDeniedException("Not your report");if(!"OPEN".equals(i.status))throw new IllegalArgumentException("Photos can only be added to open reports");
  if(file.isEmpty()||file.getSize()>5*1024*1024)throw new IllegalArgumentException("Photo must be between 1 byte and 5 MB");
  String content=file.getContentType();if(content==null||!List.of("image/png","image/jpeg","image/webp").contains(content))throw new IllegalArgumentException("Only PNG, JPEG or WEBP images are allowed");
  byte[] signature=file.getBytes();
  boolean png=signature.length>=8&&(signature[0]&255)==137&&signature[1]==80&&signature[2]==78&&signature[3]==71;
  boolean jpg=signature.length>=3&&(signature[0]&255)==255&&(signature[1]&255)==216&&(signature[2]&255)==255;
  boolean webp=signature.length>=12&&new String(signature,0,4,java.nio.charset.StandardCharsets.US_ASCII).equals("RIFF")&&new String(signature,8,4,java.nio.charset.StandardCharsets.US_ASCII).equals("WEBP");
  if(!(png||jpg||webp))throw new IllegalArgumentException("The uploaded file does not contain a supported image signature");
  Files.createDirectories(uploadPath);String name=UUID.randomUUID()+".img";Path dest=uploadPath.resolve(name).normalize();if(!dest.startsWith(uploadPath))throw new IllegalArgumentException("Invalid file");
  file.transferTo(dest);i.photoName=name;items.save(i);return Map.of("message","Photo uploaded");
 }
 @GetMapping("/items/{id}/photo") ResponseEntity<byte[]> getPhoto(java.security.Principal p,@PathVariable Long id)throws Exception{
  LostItem i=items.findById(id).orElseThrow();AppUser actor=current(p.getName());if(!"OPEN".equals(i.status)&&!i.owner.id.equals(actor.id)&&!actor.role.equals("ADMIN"))throw new org.springframework.security.access.AccessDeniedException("Not authorized");if(i.photoName==null)return ResponseEntity.notFound().build();Path f=uploadPath.resolve(i.photoName).normalize();if(!f.startsWith(uploadPath)||!Files.exists(f))return ResponseEntity.notFound().build();
  byte[] bytes=Files.readAllBytes(f);
  String mime="application/octet-stream";
  if(bytes.length>=8&&(bytes[0]&255)==137&&bytes[1]==80&&bytes[2]==78&&bytes[3]==71)mime="image/png";
  else if(bytes.length>=3&&(bytes[0]&255)==255&&(bytes[1]&255)==216&&(bytes[2]&255)==255)mime="image/jpeg";
  else if(bytes.length>=12&&new String(bytes,0,4,java.nio.charset.StandardCharsets.US_ASCII).equals("RIFF")&&new String(bytes,8,4,java.nio.charset.StandardCharsets.US_ASCII).equals("WEBP"))mime="image/webp";
  return ResponseEntity.ok().contentType(MediaType.parseMediaType(mime)).body(bytes);
 }
 @org.springframework.transaction.annotation.Transactional
 @PostMapping("/items/{id}/claims") Map<String,Object> submitClaim(java.security.Principal p,@PathVariable Long id,@Valid @RequestBody ClaimInput in){
  LostItem i=items.findById(id).orElseThrow();if(i.owner.email.equals(p.getName()))throw new IllegalArgumentException("You cannot claim your own report");if(!"OPEN".equals(i.status))throw new IllegalArgumentException("This report is no longer open");if(claims.existsByItemIdAndClaimantEmail(id,p.getName()))throw new IllegalArgumentException("You have already submitted a claim for this report");
  ItemClaim c=new ItemClaim();c.item=i;c.claimant=current(p.getName());c.message=in.message();claims.save(c);
  notificationService.send(i.owner,"A new claim was submitted for: "+i.title);return claimView(c);
 }
 @GetMapping("/claims") List<Map<String,Object>> myClaims(java.security.Principal p){return claims.findByClaimantEmailOrderByCreatedAtDesc(p.getName()).stream().map(this::claimView).toList();}
 @GetMapping("/claims/received") List<Map<String,Object>> receivedClaims(java.security.Principal p){return claims.findByItemOwnerEmailOrderByCreatedAtDesc(p.getName()).stream().map(this::claimView).toList();}
 @org.springframework.transaction.annotation.Transactional
 @PutMapping("/claims/{id}/decision") Map<String,Object> decideClaim(java.security.Principal p,@PathVariable Long id,@RequestBody Map<String,String> body){
  ItemClaim c=claims.findById(id).orElseThrow();AppUser actor=current(p.getName());if(!c.item.owner.email.equals(p.getName())&&!actor.role.equals("ADMIN"))throw new org.springframework.security.access.AccessDeniedException("Not authorized");
  String status=Objects.toString(body.get("status"),"").toUpperCase();if(!List.of("APPROVED","REJECTED").contains(status))throw new IllegalArgumentException("Decision must be APPROVED or REJECTED");if(!"PENDING".equals(c.status))throw new IllegalArgumentException("This claim has already been reviewed");
  c.status=status;if(status.equals("APPROVED")){c.item.status="RECOVERED";for(ItemClaim other:claims.findByItemOwnerEmailOrderByCreatedAtDesc(c.item.owner.email)){if(other.item.id.equals(c.item.id)&&other.id!=null&&!other.id.equals(c.id)&&"PENDING".equals(other.status)){other.status="REJECTED";claims.save(other);notificationService.send(other.claimant,"Another claim was approved for "+c.item.title+". Your claim was closed.");}}}items.save(c.item);claims.save(c);
  notificationService.send(c.claimant,"Your claim for "+c.item.title+" was "+status.toLowerCase()+".");audit.record(p.getName(),"CLAIM_"+status,"CLAIM",c.id,c.item.title);return claimView(c);
 }
 @GetMapping("/notifications/unread-count") Map<String,Long> unreadCount(java.security.Principal p){return Map.of("count",notifications.countByRecipientEmailAndIsReadFalse(p.getName()));}
 @GetMapping("/notifications") List<Map<String,Object>> myNotifications(java.security.Principal p){return notifications.findByRecipientEmailOrderByCreatedAtDesc(p.getName()).stream().map(n->Map.<String,Object>of("id",n.id,"message",n.message,"read",n.isRead,"createdAt",n.createdAt.toString())).toList();}
 @PutMapping("/notifications/{id}/read") ResponseEntity<?> readNotification(java.security.Principal p,@PathVariable Long id){AppNotification n=notifications.findById(id).orElseThrow();if(!n.recipient.email.equals(p.getName()))throw new org.springframework.security.access.AccessDeniedException("Not yours");n.isRead=true;notifications.save(n);return ResponseEntity.noContent().build();}
 @GetMapping("/preferences") Map<String,Boolean> getPreferences(java.security.Principal p){NotificationPreference x=preferences.findByUserEmail(p.getName()).orElseGet(()->{NotificationPreference z=new NotificationPreference();z.user=current(p.getName());return preferences.save(z);});return Map.of("emailEnabled",x.emailEnabled,"inAppEnabled",x.inAppEnabled);}
 @PutMapping("/preferences") Map<String,Boolean> savePreferences(java.security.Principal p,@RequestBody PreferenceInput in){NotificationPreference x=preferences.findByUserEmail(p.getName()).orElseGet(()->{NotificationPreference z=new NotificationPreference();z.user=current(p.getName());return z;});x.emailEnabled=in.emailEnabled();x.inAppEnabled=in.inAppEnabled();preferences.save(x);return Map.of("emailEnabled",x.emailEnabled,"inAppEnabled",x.inAppEnabled);}
 @GetMapping("/admin/stats") Map<String,Long> stats(){return Map.of("users",users.count(),"items",items.count(),"claims",claims.count(),"openItems",items.countByStatus("OPEN"));}
 @GetMapping("/admin/users") List<Map<String,Object>> adminUsers(){return users.findAll().stream().map(this::userView).toList();}
 @org.springframework.transaction.annotation.Transactional
 @PutMapping("/admin/users/{id}/role") Map<String,Object> changeRole(java.security.Principal p,@PathVariable Long id,@RequestBody Map<String,String> body){AppUser u=users.findById(id).orElseThrow();String role=body.get("role");if(!"STUDENT".equals(role)&&!"ADMIN".equals(role))throw new IllegalArgumentException("Invalid role");if(u.email.equals(p.getName())&&!role.equals("ADMIN"))throw new IllegalArgumentException("You cannot remove your own administrator role");if(u.active&&u.role.equals("ADMIN")&&role.equals("STUDENT")&&users.countByRoleAndActiveTrue("ADMIN")<=1)throw new IllegalArgumentException("Cannot remove the last active administrator");u.role=role;AppUser saved=users.save(u);audit.record(p.getName(),"USER_ROLE_CHANGED","USER",saved.id,saved.email+" -> "+role);return userView(saved);}
 @org.springframework.transaction.annotation.Transactional
 @PutMapping("/admin/users/{id}/active") Map<String,Object> setUserActive(java.security.Principal p,@PathVariable Long id,@RequestBody Map<String,Boolean> body){AppUser u=users.findById(id).orElseThrow();Boolean requested=body.get("active");if(requested==null)throw new IllegalArgumentException("Account active status is required");boolean active=requested;if(u.email.equals(p.getName())&&!active)throw new IllegalArgumentException("You cannot disable your own account");if(u.active&&!active&&u.role.equals("ADMIN")&&users.countByRoleAndActiveTrue("ADMIN")<=1)throw new IllegalArgumentException("Cannot disable the last active administrator");u.active=active;AppUser saved=users.save(u);audit.record(p.getName(),active?"USER_ENABLED":"USER_DISABLED","USER",saved.id,saved.email);return userView(saved);}
 @GetMapping("/admin/items") List<Map<String,Object>> adminItems(@RequestParam(required=false)String q,@RequestParam(required=false)String type){return items.findAllByOrderByCreatedAtDesc().stream().filter(i->q==null||q.isBlank()||(i.title+" "+Objects.toString(i.description,"")+" "+i.category+" "+Objects.toString(i.location,"")).toLowerCase().contains(q.toLowerCase())).filter(i->type==null||type.isBlank()||i.reportType.equalsIgnoreCase(type)).map(this::itemView).toList();}
 @GetMapping("/admin/users/page") Map<String,Object> adminUsersPage(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){if(page<0||size<1||size>100)throw new IllegalArgumentException("Invalid pagination values");Page<AppUser> result=users.findAllByOrderByCreatedAtDesc(PageRequest.of(page,size));return pageView(result.map(this::userView));}
 @GetMapping("/admin/items/page") Map<String,Object> adminItemsPage(@RequestParam(required=false)String q,@RequestParam(required=false)String type,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){if(page<0||size<1||size>100)throw new IllegalArgumentException("Invalid pagination values");String normalizedType=type==null||type.isBlank()?null:type.trim().toUpperCase(Locale.ROOT);if(normalizedType!=null&&!List.of("LOST","FOUND").contains(normalizedType))throw new IllegalArgumentException("Type must be LOST or FOUND");Page<LostItem> result=items.searchVisible(null,false,true,true,q==null||q.isBlank()?null:q.trim(),normalizedType,PageRequest.of(page,size,Sort.by(Sort.Direction.DESC,"createdAt")));return pageView(result.map(this::itemView));}
 @GetMapping("/admin/claims") List<Map<String,Object>> adminClaims(){return claims.findAll().stream().map(this::claimView).toList();}
 @GetMapping("/admin/activity") List<Map<String,Object>> adminActivity(){return audit.latest();}
}
