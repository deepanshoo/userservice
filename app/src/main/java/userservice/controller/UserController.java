package userservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import userservice.entities.UserInfoDto;
import userservice.service.UserService;

@RestController
@RequiredArgsConstructor
public class UserController {
    @Autowired
    private UserService userService;

    @PostMapping("/user/v1/createUpdate")
    public ResponseEntity<UserInfoDto> createUpdate(@RequestBody UserInfoDto userInfoDto){
        try {
            UserInfoDto user = userService.createOrUpdateUser(userInfoDto);
            return new ResponseEntity<>(user, HttpStatus.OK);
        }catch(Exception ex){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/user/v1/getUser")
    public ResponseEntity<UserInfoDto> getUser(UserInfoDto userInfoDto){
        try {
            UserInfoDto user = userService.getUser(userInfoDto);
            return new ResponseEntity<>(user, HttpStatus.OK);
        }catch(Exception ex){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/health")
    public ResponseEntity<Boolean> checkHealth(){
        return new ResponseEntity<>(true, HttpStatus.OK);
    }

    @PostMapping("/user/v1/delete")
    public ResponseEntity<String> deleteUser(@RequestBody UserInfoDto userInfoDto){
        try {
            userService.deleteUser(userInfoDto.getUserId());
            return new ResponseEntity<>("User deleted successfully", HttpStatus.OK);
        }catch(Exception ex){
            return new ResponseEntity<>("Failed to delete user", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/user/v1/deleteAll")
    public ResponseEntity<String> deleteAllUsers(){
        try {
            userService.deleteAllUsers();
            return new ResponseEntity<>("All users deleted successfully", HttpStatus.OK);
        }catch(Exception ex){
            return new ResponseEntity<>("Failed to delete users", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}
