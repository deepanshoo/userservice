package userservice.consumer;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import userservice.entities.UserInfoDto;
import userservice.service.UserService;

@Service
@RequiredArgsConstructor
public class AuthServiceConsumer
{


    @Autowired
    private UserService userService;


    @KafkaListener(topics = "user_service", groupId = "userinfo-consumer-group-v2")
    public void listen(UserInfoDto eventData) {
        System.out.println("=== KAFKA MESSAGE RECEIVED ===");
        System.out.println("EventData: " + eventData);
        
        if (eventData == null) {
            System.err.println("Received null event data!");
            return;
        }
        
        System.out.println("UserId: " + eventData.getUserId());
        System.out.println("FirstName: " + eventData.getFirstName());
        System.out.println("LastName: " + eventData.getLastName());
        System.out.println("Email: " + eventData.getEmail());
        System.out.println("PhoneNumber: " + eventData.getPhoneNumber());
        
        try{
            // Todo: Make it transactional, to handle idempotency and validate email, phoneNumber etc using redis distributed lock
            UserInfoDto result = userService.createOrUpdateUser(eventData);
            System.out.println("=== USER CREATED SUCCESSFULLY ===");
            System.out.println("Created user: " + result);
        }catch(Exception ex){
            System.err.println("=== EXCEPTION IN USER SERVICE ===");
            ex.printStackTrace();
            System.err.println("AuthServiceConsumer: Exception is thrown while consuming kafka event: " + ex.getMessage());
        }
    }

}
