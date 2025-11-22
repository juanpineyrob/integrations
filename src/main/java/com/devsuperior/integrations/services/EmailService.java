package com.devsuperior.integrations.services;

import com.devsuperior.integrations.dtos.EmailDTO;
import com.devsuperior.integrations.services.exceptions.EmailException;
import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class EmailService {

    public void sendEmail(EmailDTO emailDTO) {
        Email from = new Email(emailDTO.getFromEmail(), emailDTO.getFromName());
        String subject = emailDTO.getSubject();
        Email to = new Email(emailDTO.getTo());
        Content content = new Content(emailDTO.getContentType(), emailDTO.getBody());

        SendGrid sg = new SendGrid(System.getenv("SENDGRID_API_KEY"));

        Mail mail = new Mail(from, subject, to, content);

        Request request = new Request();

        try {
            request.setMethod(Method.POST);
            request.setEndpoint("mail/send");
            request.setBody(mail.build());
            Response response = sg.api(request);

            if(response.getStatusCode() >= 400 && response.getStatusCode() <= 500) {
                throw new EmailException(response.getBody());
            }
                System.out.println("Email send. Status = " + response.getStatusCode());
        } catch (IOException e) {
            throw new EmailException(e.getMessage());
        }
    }

}
