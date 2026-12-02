/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.service;

/**
 *
 * @author dima
 */

import java.io.UnsupportedEncodingException;
import java.util.Properties; 
import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.FileDataSource;
import javax.mail.BodyPart;
import javax.mail.Message; 
import javax.mail.MessagingException; 
import javax.mail.Multipart;
import javax.mail.Session; 
import javax.mail.Transport; 
import javax.mail.internet.InternetAddress; 
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage; 
import javax.mail.internet.MimeMultipart;
import javax.mail.internet.MimeUtility;
public class Mail {
     public  boolean sendText(String Server,String adress, String Name, String Subject, String MessageText){ 
           boolean t=false;
           Properties properties = System.getProperties(); 
           properties.setProperty("mail.smtp.host", Server); 

           Session session = Session.getDefaultInstance(properties); // default session 
           
           try { 
                MimeMessage message = new MimeMessage(session); // email message 

                message.setFrom(new InternetAddress(Name)); // setting header fields  

                message.addRecipient(Message.RecipientType.TO, new InternetAddress(adress)); 

                message.setSubject(Subject); // subject line 

                // actual mail body   
                message.setText(MessageText); 
                
                // Send message 
                Transport.send(message); 
                t=true;
               } catch (MessagingException mex){
                   t=false;
                } 
      return t;
     } 

    /**
     *
     * @param login -логин 
     * @param password -пароль
     * @param from -Адресат почты
     * @param to -кому
     * @param content - Сообщение
     * @param subject -тема
     * @param attachment -вложение путь к файлу
     * @param smtpPort - порт сервера
     * @param smtpHost  - сервер
     * @throws MessagingException
     * @throws UnsupportedEncodingException
     */
    public  boolean sendMultiMessage(String from, String to, String content, String subject, String attachment,String smtpHost) { 
         boolean f=false;
        try {
             Properties props = System.getProperties();
             props.put("mail.smtp.host", smtpHost);

             Session session = Session.getDefaultInstance(props);
             
             MimeMessage msg = new MimeMessage(session);
             
             msg.setFrom(new InternetAddress(from));
             msg.setRecipient(Message.RecipientType.TO, new InternetAddress(to));
             msg.setSubject(subject);
             
             BodyPart messageBodyPart = new MimeBodyPart();
             messageBodyPart.setText(content);
             Multipart multipart = new MimeMultipart();
             multipart.addBodyPart(messageBodyPart);
             
             MimeBodyPart attachmentBodyPart = new MimeBodyPart();
             DataSource source = new FileDataSource(attachment);
             
             attachmentBodyPart.setDataHandler(new DataHandler(source));
             attachmentBodyPart.setFileName(MimeUtility.encodeText(source.getName()));
             multipart.addBodyPart(attachmentBodyPart);
             
             msg.setContent(multipart);
              
             Transport.send(msg);
             f=true;
         } catch (MessagingException ex) {
             String Mes="Ошибка отправки сообщения с файлом"+attachment;
             Error(Mes); 
         } catch (UnsupportedEncodingException ex) {
            String Mes="Ошибка отправки сообщения с файлом"+attachment;
             Error(Mes); 
         }
        return f;
    } 
    private void Error(String mes){
        LogError er  = new LogError();
        er.ErrorLog(mes);
        er.ErrorMail(mes);
    }

 
} 

