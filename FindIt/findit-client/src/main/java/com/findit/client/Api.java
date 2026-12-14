package com.findit.client;

import com.fasterxml.jackson.databind.*;
import java.net.URI;
import java.net.http.*;
import java.nio.file.*;
import java.util.*;

class Api {
 static final HttpClient HTTP=HttpClient.newBuilder().connectTimeout(java.time.Duration.ofSeconds(8)).build();
 static final String BASE=System.getProperty("findit.api",System.getenv().getOrDefault("FINDIT_API","http://localhost:8080/api"));
 static String token;
 static final ObjectMapper JSON=new ObjectMapper();
 static HttpRequest.Builder request(String path) {
  HttpRequest.Builder b=HttpRequest.newBuilder(URI.create(BASE+path)).timeout(java.time.Duration.ofSeconds(20));
  if(token!=null)b.header("Authorization","Bearer "+token);
  return b;
 }
 static JsonNode call(String method,String path,Object body)throws Exception{
  HttpRequest.Builder b=request(path).header("Content-Type","application/json");
  String data=body==null?"":JSON.writeValueAsString(body);
  b.method(method,body==null?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofString(data));
  HttpResponse<String> r=HTTP.send(b.build(),HttpResponse.BodyHandlers.ofString());
  if(r.statusCode()<200||r.statusCode()>=300)throw new RuntimeException("Server returned "+r.statusCode()+": "+r.body());
  return r.body().isBlank()?JSON.createObjectNode():JSON.readTree(r.body());
 }
 static JsonNode get(String p)throws Exception{return call("GET",p,null);}
 static JsonNode post(String p,Object b)throws Exception{return call("POST",p,b);}
 static JsonNode put(String p,Object b)throws Exception{return call("PUT",p,b);}
 static void delete(String p)throws Exception{call("DELETE",p,null);}
 static JsonNode upload(String path,Path file)throws Exception {
  String boundary="FindItBoundary"+UUID.randomUUID();
  String filename=file.getFileName().toString().replace("\"","");
  String mime=Files.probeContentType(file);
  if(mime==null)mime="application/octet-stream";
  long size=Files.size(file);if(size<1||size>5L*1024*1024)throw new IllegalArgumentException("Photo must be between 1 byte and 5 MB");
  byte[] bytes=Files.readAllBytes(file);
  byte[] head=("--"+boundary+"\r\nContent-Disposition: form-data; name=\"file\"; filename=\""+filename+"\"\r\nContent-Type: "+mime+"\r\n\r\n").getBytes(java.nio.charset.StandardCharsets.UTF_8);
  byte[] tail=("\r\n--"+boundary+"--\r\n").getBytes(java.nio.charset.StandardCharsets.UTF_8);
  byte[] body=new byte[head.length+bytes.length+tail.length];
  System.arraycopy(head,0,body,0,head.length);System.arraycopy(bytes,0,body,head.length,bytes.length);System.arraycopy(tail,0,body,head.length+bytes.length,tail.length);
  HttpRequest req=request(path).header("Content-Type","multipart/form-data; boundary="+boundary).POST(HttpRequest.BodyPublishers.ofByteArray(body)).build();
  HttpResponse<String> r=HTTP.send(req,HttpResponse.BodyHandlers.ofString());
  if(r.statusCode()<200||r.statusCode()>=300)throw new RuntimeException("Photo upload failed ("+r.statusCode()+"): "+r.body());
  return r.body().isBlank()?JSON.createObjectNode():JSON.readTree(r.body());
 }
 static byte[] photo(long id)throws Exception {
  HttpResponse<byte[]> r=HTTP.send(request("/items/"+id+"/photo").GET().build(),HttpResponse.BodyHandlers.ofByteArray());
  if(r.statusCode()==404)return null;
  if(r.statusCode()<200||r.statusCode()>=300)throw new RuntimeException("Photo download failed: "+r.statusCode());
  return r.body();
 }
}
