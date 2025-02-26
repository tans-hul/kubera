package com.example.Kubera.services.CommanService;

import com.example.Kubera.Entity.AgentInfo;
import com.example.Kubera.Entity.JewellersInfo;
import com.example.Kubera.repositories.AgentRepository;
import com.example.Kubera.repositories.ArtistRepository;
import com.example.Kubera.repositories.JewellerRepository;
import com.twilio.exception.ApiException;
import com.twilio.rest.api.v2010.account.Call;
import com.twilio.type.PhoneNumber;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class TwilioService {
    private static final Logger logger = LoggerFactory.getLogger(TwilioService.class);

    @Value("${twilio.phone.number}")
    private String twilioPhoneNumber;

    @Value("${app.base.url}")
    private String baseUrl;

    @Autowired
    private AgentRepository agentRepository;

    @Autowired
    private JewellerRepository jewellerRepository;

    @Autowired
    private ArtistRepository artistRepository;

    /**
     * Initiates a call between two parties using Twilio as an intermediary
     *
     * @param userPhone The phone number of the user to call first
     * @param agentPhone The phone number to connect the user with
     * @return Call SID or error message
     */
    private String callFromUser(String userPhone, String agentPhone) {
        logger.debug("Initiating call from {} to {} via Twilio number {}", userPhone, agentPhone, twilioPhoneNumber);

        try {
            // Create the TwiML URL
//            URI twimlUrl = URI.create(baseUrl + "/api/calls/connect?targetPhone=" + agentPhone);
//            logger.debug("Using TwiML URL: {}", twimlUrl);

            // Initiate the call
            Call call = Call.creator(
                    new PhoneNumber(userPhone),
                    new PhoneNumber(twilioPhoneNumber),
                    generateConnectTwiml(agentPhone)
            ).create();

            logger.info("Call successfully initiated with SID: {}", call.getSid());
            return "Call initiated with SID: " + call.getSid();
        } catch (ApiException e) {
            logger.error("Twilio API error while initiating call: {} - {}", e.getCode(), e.getMessage(), e);
            return "Failed to initiate call: " + e.getMessage();
        } catch (Exception e) {
            logger.error("Unexpected error while initiating call", e);
            return "Failed to initiate call due to system error: " + e.getMessage();
        }
    }

    /**
     * Generates TwiML for connecting a call to the target number
     * This should be exposed as a public endpoint in a controller
     *
     * @param targetPhone The phone number to connect to
     * @return TwiML response as a string
     */
    public String generateConnectTwiml(String targetPhone) {
        logger.debug("Generating TwiML to connect call to: {}", targetPhone);

        // TwiML to connect the call to the target
        return "<Response>" +
                "<Dial callerId=\"" + twilioPhoneNumber + "\">" +
                "<Number>" + targetPhone + "</Number>" +
                "</Dial>" +
                "</Response>";
    }

    /**
     * Initiates a call from an agent to a jeweler
     * Verifies the relationship before initiating the call
     *
     * @param agentId The ID of the agent
     * @param jewelerId The ID of the jeweler
     * @return Call SID or error message
     */
    public String callFromAgentToJeweler(Long agentId, Long jewelerId) {
        logger.info("Processing call request from Agent ID: {} to Jeweler ID: {}", agentId, jewelerId);

        try {
            // Fetch agent information
            AgentInfo agentInfo = agentRepository.findById(agentId)
                    .orElseThrow(() -> {
                        logger.error("Agent with ID {} not found", agentId);
                        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Agent not found");
                    });
            logger.debug("Found agent: {}", agentInfo.getName());

            // Fetch jeweler information
            JewellersInfo jewellersInfo = jewellerRepository.findById(jewelerId)
                    .orElseThrow(() -> {
                        logger.error("Jeweler with ID {} not found", jewelerId);
                        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Jeweler not found");
                    });
            logger.debug("Found jeweler: {}", jewellersInfo.getName());

            // Verify relationship between agent and jeweler
            if (!agentInfo.getJewellers().contains(jewellersInfo)) {
                logger.warn("Authorization failure: Agent ID {} is not connected to Jeweler ID {}",
                        agentId, jewelerId);
                return "Error: Agent is not authorized to contact this jeweler";
            }

            // Validate phone numbers
            if (isInvalidPhoneNumber(agentInfo.getPhoneNumber())) {
                logger.error("Invalid agent phone number: {}", agentInfo.getPhoneNumber());
                return "Error: Invalid agent phone number";
            }

            if (isInvalidPhoneNumber(jewellersInfo.getPhoneNumber())) {
                logger.error("Invalid jeweler phone number: {}", jewellersInfo.getPhoneNumber());
                return "Error: Invalid jeweler phone number";
            }

            // Initiate the call
            logger.info("Initiating call from agent {} to jeweler {}",
                    agentInfo.getName(), jewellersInfo.getName());
            return callFromUser(agentInfo.getPhoneNumber(), jewellersInfo.getPhoneNumber());

        } catch (ResponseStatusException e) {
            // Rethrow Spring exceptions
            throw e;
        } catch (NoSuchElementException e) {
            logger.error("Entity not found", e);
            return "Error: Required entity not found";
        } catch (Exception e) {
            logger.error("Unexpected error while processing call from Agent ID: {} to Jeweler ID: {}",
                    agentId, jewelerId, e);
            return "Error in making call: " + e.getMessage();
        }
    }

    /**
     * Initiates a call from a jeweler to their assigned agent
     * Verifies the relationship before initiating the call
     *
     * @param jewelerId The ID of the jeweler
     * @return Call SID or error message
     */
    public String callFromJewelerToAgent(Long jewelerId) {
        logger.info("Processing call request from Jeweler ID: {} to their agent", jewelerId);

        try {
            // Fetch jeweler information
            JewellersInfo jewellersInfo = jewellerRepository.findById(jewelerId)
                    .orElseThrow(() -> {
                        logger.error("Jeweler with ID {} not found", jewelerId);
                        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Jeweler not found");
                    });
            logger.debug("Found jeweler: {}", jewellersInfo.getName());

            // Get the agent for this jeweler
            AgentInfo agentInfo = jewellersInfo.getAgent();

            // Check if the jeweler has an assigned agent
            if (agentInfo == null) {
                logger.warn("Jeweler ID {} does not have an assigned agent", jewelerId);
                return "Error: Jeweler does not have an assigned agent";
            }
            logger.debug("Found assigned agent: {}", agentInfo.getName());

            // Verify relationship between jeweler and agent (double-check bidirectional relationship)
            if (!agentInfo.getJewellers().contains(jewellersInfo)) {
                logger.warn("Relationship verification failed: Agent ID {} is not connected to Jeweler ID {}",
                        agentInfo.getId(), jewelerId);
                return "Error: Agent is not properly connected to this jeweler";
            }

            // Validate phone numbers
            if (isInvalidPhoneNumber(jewellersInfo.getPhoneNumber())) {
                logger.error("Invalid jeweler phone number: {}", jewellersInfo.getPhoneNumber());
                return "Error: Invalid jeweler phone number";
            }

            if (isInvalidPhoneNumber(agentInfo.getPhoneNumber())) {
                logger.error("Invalid agent phone number: {}", agentInfo.getPhoneNumber());
                return "Error: Invalid agent phone number";
            }

            // Initiate the call
            logger.info("Initiating call from jeweler {} to agent {}",
                    jewellersInfo.getName(), agentInfo.getName());
            return callFromUser(jewellersInfo.getPhoneNumber(), agentInfo.getPhoneNumber());

        } catch (ResponseStatusException e) {
            // Rethrow Spring exceptions
            throw e;
        } catch (NoSuchElementException e) {
            logger.error("Entity not found", e);
            return "Error: Required entity not found";
        } catch (Exception e) {
            logger.error("Unexpected error while processing call from Jeweler ID: {} to their agent",
                    jewelerId, e);
            return "Error in making call: " + e.getMessage();
        }
    }




    /**
     * Validates a phone number is in E.164 format
     *
     * @param phoneNumber The phone number to validate
     * @return true if the phone number is invalid
     */
    private boolean isInvalidPhoneNumber(String phoneNumber) {
        // Basic validation for E.164 format
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            return true;
        }

        // Should start with + and contain only digits after that
        if (!phoneNumber.startsWith("+") || phoneNumber.length() < 8) {
            return true;
        }

        for (int i = 1; i < phoneNumber.length(); i++) {
            if (!Character.isDigit(phoneNumber.charAt(i))) {
                return true;
            }
        }

        return false;
    }
}