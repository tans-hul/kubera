package com.example.Kubera.Security;
import com.twilio.Twilio;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

public class TwillioConfig {

    private static final Logger logger = org.slf4j.LoggerFactory.getLogger(TwillioConfig.class);

    @Value("${twilio.account.sid}")
    private String accountSid;



    public void init() {


    }
}
