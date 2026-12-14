package com.findit.server;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
interface UserRepository extends JpaRepository<AppUser,Long>{ Optional<AppUser> findByEmail(String email); long countByRoleAndActiveTrue(String role); org.springframework.data.domain.Page<AppUser> findAllByOrderByCreatedAtDesc(org.springframework.data.domain.Pageable pageable); }
interface ItemRepository extends JpaRepository<LostItem,Long>{
 List<LostItem> findAllByOrderByCreatedAtDesc();
 List<LostItem> findByOwnerEmailOrderByCreatedAtDesc(String email);
 long countByStatus(String status);
 @Query(value="select i from LostItem i where (:mine = false or i.owner.id = :ownerId) and (i.status = 'OPEN' or (:mine = true and i.owner.id = :ownerId) or (:includeClosed = true and :admin = true)) and (:q is null or lower(concat(coalesce(i.title,''),' ',coalesce(i.description,''),' ',coalesce(i.category,''),' ',coalesce(i.location,''))) like lower(concat('%',:q,'%'))) and (:type is null or i.reportType = :type)", countQuery="select count(i) from LostItem i where (:mine = false or i.owner.id = :ownerId) and (i.status = 'OPEN' or (:mine = true and i.owner.id = :ownerId) or (:includeClosed = true and :admin = true)) and (:q is null or lower(concat(coalesce(i.title,''),' ',coalesce(i.description,''),' ',coalesce(i.category,''),' ',coalesce(i.location,''))) like lower(concat('%',:q,'%'))) and (:type is null or i.reportType = :type)")
 Page<LostItem> searchVisible(@Param("ownerId") Long ownerId, @Param("mine") boolean mine, @Param("includeClosed") boolean includeClosed, @Param("admin") boolean admin, @Param("q") String q, @Param("type") String type, Pageable pageable);
}
interface ClaimRepository extends JpaRepository<ItemClaim,Long>{ List<ItemClaim> findByClaimantEmailOrderByCreatedAtDesc(String email); List<ItemClaim> findByItemOwnerEmailOrderByCreatedAtDesc(String email); boolean existsByItemIdAndClaimantEmail(Long itemId,String email); }
interface NotificationRepository extends JpaRepository<AppNotification,Long>{
 List<AppNotification> findByRecipientEmailOrderByCreatedAtDesc(String email);
 long countByRecipientEmailAndIsReadFalse(String email);
}
interface PreferenceRepository extends JpaRepository<NotificationPreference,Long>{ Optional<NotificationPreference> findByUserEmail(String email); }

interface AuditRepository extends JpaRepository<AuditEvent,Long>{ List<AuditEvent> findTop100ByOrderByCreatedAtDesc(); }
