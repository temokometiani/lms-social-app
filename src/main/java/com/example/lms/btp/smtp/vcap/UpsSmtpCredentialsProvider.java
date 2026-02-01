package com.example.lms.btp.smtp.vcap;

import com.example.lms.btp.smtp.SmtpCredentials;
import com.example.lms.btp.smtp.SmtpCredentialsProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("cloud")
public class UpsSmtpCredentialsProvider implements SmtpCredentialsProvider {

    private final CloudUpsSmtpProperties props;

    public UpsSmtpCredentialsProvider(CloudUpsSmtpProperties props) {
        this.props = props;
    }

    @Override
    public SmtpCredentials get() {
        return new SmtpCredentials(
                props.host(),
                props.port(),
                props.user(),
                props.password(),
                props.from()
        );
    }
}
