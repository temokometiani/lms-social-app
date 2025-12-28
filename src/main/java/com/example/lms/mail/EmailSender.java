package com.example.lms.mail;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;


/** simulation log only
*i will use javamailsender here in next stages
*/
@Slf4j
@Service
public class EmailSender {

    /**
     * This method runs asynchronously on the custom "mailExecutor" thread pool.
     * For now it only logs to prove threading; next step will integrate JavaMailSender + Mailtrap.
     */
    @Async("mailExecutor")
    public void sendAsync(String to, String subject, String body) {
        log.info("Sending email to={} subject='{}' on thread={}", to, subject, Thread.currentThread().getName());


    }
}
