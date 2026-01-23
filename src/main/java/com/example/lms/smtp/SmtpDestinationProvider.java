//package com.example.lms.smtp;
//
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//
//public class SmtpDestinationProvider implements SmtpCredentialsProvider {
//
//    private static final Logger log = LoggerFactory.getLogger(SmtpDestinationProvider.class);
//
//    private final SmtpCredentialsProvider primary;
//    private final SmtpCredentialsProvider fallback; // optional
//
//    public SmtpDestinationProvider(SmtpCredentialsProvider primary, SmtpCredentialsProvider fallback) {
//        this.primary = primary;
//        this.fallback = fallback;
//    }
//
//    @Override
//    public SmtpCredentials get() {
//        try {
//            return primary.get();
//        } catch (Exception ex) {
//            if (fallback == null) throw ex;
//
//            log.warn("Primary SMTP provider failed ({}). Falling back to {}",
//                    primary.getClass().getSimpleName(),
//                    fallback.getClass().getSimpleName(),
//                    ex);
//
//            return fallback.get();
//        }
//    }
//}
