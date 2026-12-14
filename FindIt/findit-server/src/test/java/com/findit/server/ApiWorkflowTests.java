package com.findit.server;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import java.util.Map;
import java.util.UUID;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc
class ApiWorkflowTests {
 @Autowired MockMvc mvc; @Autowired ObjectMapper mapper; @Autowired UserRepository users;
 private String register(String email) throws Exception {
  String body=mapper.writeValueAsString(Map.of("fullName","Test Student","email",email,"password","StrongPass123!"));
  MvcResult result=mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk()).andReturn();
  return mapper.readTree(result.getResponse().getContentAsString()).path("token").asText();
 }
 @Test void registrationReturnsUsableBearerToken() throws Exception {String token=register("student-"+UUID.randomUUID()+"@example.test");mvc.perform(get("/api/me").header("Authorization","Bearer "+token)).andExpect(status().isOk()).andExpect(jsonPath("$.role").value("STUDENT"));}
 @Test void studentCannotAccessAdminEndpoints() throws Exception {String token=register("student-"+UUID.randomUUID()+"@example.test");mvc.perform(get("/api/admin/users").header("Authorization","Bearer "+token)).andExpect(status().isForbidden());}
 @Test void ownerCannotClaimOwnReport() throws Exception {String token=register("student-"+UUID.randomUUID()+"@example.test");String item=mapper.writeValueAsString(Map.of("title","Blue notebook","category","Stationery","reportType","FOUND","description","Test item","location","Library"));MvcResult created=mvc.perform(post("/api/items").header("Authorization","Bearer "+token).contentType(MediaType.APPLICATION_JSON).content(item)).andExpect(status().isOk()).andReturn();JsonNode node=mapper.readTree(created.getResponse().getContentAsString());String claim=mapper.writeValueAsString(Map.of("message","This is mine"));mvc.perform(post("/api/items/"+node.path("id").asLong()+"/claims").header("Authorization","Bearer "+token).contentType(MediaType.APPLICATION_JSON).content(claim)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").exists());}
 @Test void closedReportsAreVisibleOnlyToTheirOwnerOrAdmin() throws Exception {String ownerToken=register("owner-"+UUID.randomUUID()+"@example.test");String otherToken=register("other-"+UUID.randomUUID()+"@example.test");String item=mapper.writeValueAsString(Map.of("title","Closed test item","category","Books","reportType","LOST","description","Private closed report","location","Hall"));MvcResult created=mvc.perform(post("/api/items").header("Authorization","Bearer "+ownerToken).contentType(MediaType.APPLICATION_JSON).content(item)).andExpect(status().isOk()).andReturn();long id=mapper.readTree(created.getResponse().getContentAsString()).path("id").asLong();mvc.perform(delete("/api/items/"+id).header("Authorization","Bearer "+ownerToken)).andExpect(status().isNoContent());mvc.perform(get("/api/items?includeClosed=true").header("Authorization","Bearer "+otherToken)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));mvc.perform(get("/api/items?mine=true").header("Authorization","Bearer "+ownerToken)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));mvc.perform(get("/api/items/"+id).header("Authorization","Bearer "+otherToken)).andExpect(status().isForbidden());}

 @Test void eventDateIsSavedAndReturned() throws Exception {
  String token=register("date-"+UUID.randomUUID()+"@example.test");
  String body=mapper.writeValueAsString(Map.of("title","Date test item","category","Books","reportType","LOST","description","Date persistence","location","Library","eventDate","2026-11-20"));
  MvcResult result=mvc.perform(post("/api/items").header("Authorization","Bearer "+token).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk()).andReturn();
  JsonNode created=mapper.readTree(result.getResponse().getContentAsString());
  org.junit.jupiter.api.Assertions.assertEquals("2026-11-20T00:00:00Z",created.path("eventDate").asText());
 }
 @Test void unreadCountEndpointReturnsOnlyUnreadNotifications() throws Exception {
  String token=register("notify-"+UUID.randomUUID()+"@example.test");
  mvc.perform(get("/api/notifications/unread-count").header("Authorization","Bearer "+token)).andExpect(status().isOk()).andExpect(jsonPath("$.count").value(0));
 }

 @Test void disabledAccountCannotUseExistingTokenOrLogin() throws Exception {String email="disabled-"+UUID.randomUUID()+"@example.test";String token=register(email);AppUser user=users.findByEmail(email).orElseThrow();user.active=false;users.save(user);mvc.perform(get("/api/me").header("Authorization","Bearer "+token)).andExpect(status().is4xxClientError());String login=mapper.writeValueAsString(Map.of("email",email,"password","StrongPass123!"));mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(login)).andExpect(status().isUnauthorized());}

 @Test void reportPaginationReturnsMetadataAndOnlyRequestedPage() throws Exception {
  String token=register("page-"+UUID.randomUUID()+"@example.test");
  for(int i=0;i<3;i++){
   String body=mapper.writeValueAsString(Map.of("title","Page item "+i,"category","Books","reportType","LOST","description","Pagination test","location","Library"));
   mvc.perform(post("/api/items").header("Authorization","Bearer "+token).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk());
  }
  mvc.perform(get("/api/items/page?page=0&size=2").header("Authorization","Bearer "+token))
    .andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(2))
    .andExpect(jsonPath("$.totalElements").value(3)).andExpect(jsonPath("$.totalPages").value(2))
    .andExpect(jsonPath("$.hasNext").value(true));
 }
 @Test void paginationRejectsUnreasonablePageSizes() throws Exception {
  String token=register("pagesize-"+UUID.randomUUID()+"@example.test");
  mvc.perform(get("/api/items/page?size=500").header("Authorization","Bearer "+token))
    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").exists());
 }

}
