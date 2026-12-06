package com.prysh.notification_service.service;

import com.prysh.notification_service.dto.NotificationRequest;
import com.prysh.notification_service.dto.NotificationResponse;
import com.prysh.notification_service.entity.Notification;
import com.prysh.notification_service.enums.NotificationStatus;
import com.prysh.notification_service.exception.NotificationNotFound;
import com.prysh.notification_service.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationService {
    private final NotificationRepository notificationRepository;

    @Transactional
    public NotificationResponse createNotification(NotificationRequest request){
        Notification notification=new Notification();
        notification.setUserId(request.userId());
        notification.setTitle(request.title());
        notification.setMessage(request.message());
        notification.setType(request.type());
        notification.setStatus(NotificationStatus.UNREAD);
        Notification savedNotification=notificationRepository.save(notification);
        return mapToResponse(savedNotification);
    }

    public List<NotificationResponse> getNotificationByUserId(Long userId){
        List<Notification> notifications=notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return notifications.stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<NotificationResponse> getUnreadNotifications(Long userId){
        return notificationRepository.findByUserIdAndStatusOrderByCreatedAtDesc(userId,NotificationStatus.UNREAD)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public NotificationResponse markAsRead(Long notificationId){
        Notification notification=notificationRepository.findById(notificationId)
                .orElseThrow(()->
                        new NotificationNotFound("Notification with id "+notificationId+" Not Found"));
        if(notification.getStatus()==NotificationStatus.UNREAD){
            notification.setStatus(NotificationStatus.READ);
            notification.setReadAt(LocalDateTime.now());
        }
        Notification savedNotification=notificationRepository.save(notification);
        return mapToResponse(savedNotification);
    }

    public List<NotificationResponse> getNotificationByUserIdAndStatus(Long userId,NotificationStatus status){
        List<Notification> notifications=notificationRepository.findByUserIdAndStatusOrderByCreatedAtDesc(userId,status);
        return notifications.stream()
                .map(this::mapToResponse)
                .toList();
    }

    private NotificationResponse mapToResponse(Notification notification){
        return new NotificationResponse(
                notification.getId(),
                notification.getUserId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getType(),
                notification.getStatus(),
                notification.getCreatedAt(),
                notification.getReadAt()
        );
    }
}
