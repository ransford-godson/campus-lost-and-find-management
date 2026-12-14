package com.findit.server;

import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.*;

@Service
class AuditService {
 private final AuditRepository repository;
 AuditService(AuditRepository repository){this.repository=repository;}
 void record(String actor,String action,String targetType,Long targetId,String details){AuditEvent e=new AuditEvent();e.actorEmail=actor;e.action=action;e.targetType=targetType;e.targetId=targetId;e.details=details;repository.save(e);}
 List<Map<String,Object>> latest(){return repository.findTop100ByOrderByCreatedAtDesc().stream().map(e->{Map<String,Object> m=new LinkedHashMap<>();m.put("id",e.id);m.put("actorEmail",e.actorEmail);m.put("action",e.action);m.put("targetType",e.targetType);m.put("targetId",e.targetId);m.put("details",Objects.toString(e.details,""));m.put("createdAt",e.createdAt.toString());return m;}).toList();}
}
