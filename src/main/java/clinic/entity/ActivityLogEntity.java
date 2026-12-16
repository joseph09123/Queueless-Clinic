package clinic.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name="activity_logs",indexes=@Index(columnList="created_at")) public class ActivityLogEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; @Column(name="actor_username",length=30) private String actorUsername; @Column(nullable=false,length=80) private String action; @Column(name="entity_type",length=80) private String entityType; @Column(name="entity_id",length=80) private String entityId; @Column(length=500) private String details; @Column(name="created_at",nullable=false) private LocalDateTime createdAt=LocalDateTime.now(); protected ActivityLogEntity(){} public ActivityLogEntity(String actor,String action,String type,String entityId,String details){this.actorUsername=actor;this.action=action;this.entityType=type;this.entityId=entityId;this.details=details;} public Long getId(){return id;} public String getActorUsername(){return actorUsername;} public String getAction(){return action;} public String getEntityType(){return entityType;} public String getEntityId(){return entityId;} public String getDetails(){return details;} public LocalDateTime getCreatedAt(){return createdAt;}
}
