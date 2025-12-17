package userservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import userservice.entities.UserInfo;
import userservice.entities.UserInfoDto;
import userservice.repository.UserRepository;

import java.util.Optional;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

@Service
@RequiredArgsConstructor
public class UserService
{
    @Autowired
    private final UserRepository userRepository;

    public UserInfoDto createOrUpdateUser(UserInfoDto userInfoDto){
        System.out.println("=== CREATING/UPDATING USER ===");
        System.out.println("Input UserInfoDto: " + userInfoDto);
        
        if (userInfoDto == null) {
            throw new IllegalArgumentException("UserInfoDto cannot be null");
        }
        
        if (userInfoDto.getUserId() == null) {
            throw new IllegalArgumentException("UserId cannot be null");
        }
        
        UnaryOperator<UserInfo> updatingUser = existingUser -> {
            System.out.println("Updating existing user: " + existingUser.getUserId());
            existingUser.setFirstName(userInfoDto.getFirstName());
            existingUser.setLastName(userInfoDto.getLastName());
            existingUser.setPhoneNumber(userInfoDto.getPhoneNumber());
            existingUser.setEmail(userInfoDto.getEmail());
            existingUser.setProfilePic(userInfoDto.getProfilePic());
            return userRepository.save(existingUser);
        };

        Supplier<UserInfo> createUser = () -> {
            System.out.println("Creating new user with ID: " + userInfoDto.getUserId());
            UserInfo newUser = userInfoDto.transformToUserInfo();
            System.out.println("Transformed UserInfo: " + newUser);
            return userRepository.save(newUser);
        };

        UserInfo userInfo = userRepository.findByUserId(userInfoDto.getUserId())
                .map(updatingUser)
                .orElseGet(createUser);
                
        System.out.println("Final saved user: " + userInfo);
        
        return new UserInfoDto(
                userInfo.getUserId(),
                null,
                userInfo.getFirstName(),
                userInfo.getLastName(),
                userInfo.getPhoneNumber(),
                userInfo.getEmail(),
                userInfo.getProfilePic()
        );
    }

    public UserInfoDto getUser(UserInfoDto userInfoDto) throws Exception{
        Optional<UserInfo> userInfoDtoOpt = userRepository.findByUserId(userInfoDto.getUserId());
        if(userInfoDtoOpt.isEmpty()){
            throw new Exception("User not found");
        }
        UserInfo userInfo = userInfoDtoOpt.get();
        return new UserInfoDto(
                userInfo.getUserId(),
                null,
                userInfo.getFirstName(),
                userInfo.getLastName(),
                userInfo.getPhoneNumber(),
                userInfo.getEmail(),
                userInfo.getProfilePic()
        );
    }

    public void deleteUser(String userId) {
        userRepository.findByUserId(userId).ifPresent(userRepository::delete);
    }

    public void deleteAllUsers() {
        userRepository.deleteAll();
    }

}