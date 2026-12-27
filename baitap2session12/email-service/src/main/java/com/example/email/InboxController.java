package com.example.email;

import com.icegreen.greenmail.util.GreenMail;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InboxController {
    private final GreenMail inbox;

    public InboxController(GreenMail inbox) {
        this.inbox = inbox;
    }

    public record Mail(String to, String subject, String content) {}

    @GetMapping("/api/v1/emails")
    public List<Mail> emails() throws MessagingException, IOException {
        List<Mail> result = new ArrayList<>();
        for (MimeMessage mail : inbox.getReceivedMessages()) {
            result.add(new Mail(mail.getAllRecipients()[0].toString(),
                    mail.getSubject(), mail.getContent().toString()));
        }
        return result;
    }
}
