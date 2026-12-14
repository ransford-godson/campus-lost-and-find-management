package com.findit.server;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
class NotificationService {
 private final NotificationRepository notifications;
 private final PreferenceRepository preferences;
 private final ObjectProvider<JavaMailSender> mailSenders;
 private final String smtpHost;
 private final String fromAddress;
 NotificationService(NotificationRepository notifications, PreferenceRepository preferences, ObjectProvider<JavaMailSender> mailSenders, @Value("${spring.mail.host:}") String smtpHost, @Value("${findit.mail.from:no-reply@findit.local}") String fromAddress) {
  this.notifications=notifications;this.preferences=preferences;this.mailSenders=mailSenders;this.smtpHost=smtpHost;this.fromAddress=fromAddress;
 }
 void send(AppUser recipient,String message) {
  NotificationPreference pref=preferences.findByUserEmail(recipient.email).orElse(null);
  if(pref==null||pref.inAppEnabled){AppNotification n=new AppNotification();n.recipient=recipient;n.message=message;notifications.save(n);}
  if(pref!=null&&pref.emailEnabled&&!smtpHost.isBlank()){
   JavaMailSender sender=mailSenders.getIfAvailable();
   if(sender!=null){try{SimpleMailMessage mail=new SimpleMailMessage();mail.setFrom(fromAddress);mail.setTo(recipient.email);mail.setSubject("FindIt notification");mail.setText(message);sender.send(mail);}catch(Exception ex){System.err.println("FindIt email notification failed: "+ex.getMessage());}}
  }
 }
}
