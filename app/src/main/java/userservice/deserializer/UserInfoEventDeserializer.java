package userservice.deserializer;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.common.serialization.Deserializer;
import userservice.entities.UserInfoDto;

import java.util.Map;

public class UserInfoEventDeserializer implements Deserializer<UserInfoDto> {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override 
    public void close() {
        // No resources to close
    }
    
    @Override 
    public void configure(Map<String, ?> arg0, boolean arg1) {
        // No configuration needed
    }

    @Override
    public UserInfoDto deserialize(String topic, byte[] data) {
        if (data == null) {
            return null;
        }
        
        System.out.println("=== DESERIALIZING MESSAGE ===");
        System.out.println("Raw message: " + new String(data));
        
        try {
            // Parse the JSON to extract the fields we need
            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> eventMap = mapper.readValue(data, Map.class);
            
            UserInfoDto userInfoDto = new UserInfoDto();
            userInfoDto.setUserId((String) eventMap.get("user_id"));
            userInfoDto.setFirstName((String) eventMap.get("first_name"));
            userInfoDto.setLastName((String) eventMap.get("last_name"));
            userInfoDto.setEmail((String) eventMap.get("email"));
            
            // Handle phone_number which might be Integer or Long
            Object phoneNumber = eventMap.get("phone_number");
            if (phoneNumber instanceof Integer) {
                userInfoDto.setPhoneNumber(((Integer) phoneNumber).longValue());
            } else if (phoneNumber instanceof Long) {
                userInfoDto.setPhoneNumber((Long) phoneNumber);
            }
            
            System.out.println("Deserialized successfully: " + userInfoDto);
            return userInfoDto;
        } catch (Exception e) {
            System.err.println("=== DESERIALIZATION FAILED ===");
            e.printStackTrace();
            throw new RuntimeException("Failed to deserialize UserInfoEvent", e);
        }
    }
}