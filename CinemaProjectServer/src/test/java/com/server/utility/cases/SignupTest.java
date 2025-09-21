package com.server.utility.cases;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.server.enums.ResponseStatus;
import com.server.schemas.User;
import com.server.schemas.UserData;
import com.server.service.UserDataService;
import com.server.service.UserService;
import com.server.utility.Request;
import com.server.utility.Response;
import com.server.utility.adapters.LocalDateAdapter;
import com.server.utility.adapters.LocalDateTimeAdapter;
import com.server.utility.gson.DeserializeExclusionStrategy;
import com.server.utility.gson.SerializeExclusionStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class SignupTest {

    private Signup signup;
    private Gson gson;
    private Request request;
    private Response response;
    private UserDataService userDataService;
    private UserService userService;

    @BeforeEach
    void setUp() {
        signup = new Signup();
        gson = new GsonBuilder()
                .addSerializationExclusionStrategy(new SerializeExclusionStrategy())
                .addDeserializationExclusionStrategy(new DeserializeExclusionStrategy())
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
        request = new Request();
        response = new Response();
        userDataService = new UserDataService();
        userService = new UserService();
    }

    @Test
    void testRegisterWithValidData() {
        User validUser = new User();
        validUser.setLogin("validLogin");
        validUser.setPassword("validPassword");
        validUser.setBlocked(false);
        validUser.setRole("User");
        UserData validUserData = new UserData();
        validUserData.setFirstName("firstName");
        validUserData.setLastName("lastName");
        validUserData.setCash(0);
        validUserData.setIconURL("https://t3.ftcdn.net/jpg/03/53/11/00/360_F_353110097_nbpmfn9iHlxef4EDIhXB1tdTD0lcWhG9.jpg");
        validUserData.setGender("Male");
        validUserData.setEmail("lalala@email.com");
        validUserData.setPhone("+375297586321");
        validUser.setUserData(validUserData);
        request.setRequestMessage(gson.toJson(validUser));

        assertNull(userDataService.findObjectEmail("lalala@email.com"));
        assertNull(userDataService.findObjectPhone("+375297586321"));
        assertNull(userService.findObjectLogin("validLogin"));

        User result = signup.register(gson, request, response, userDataService, userService);

        assertNotNull(result);
        assertEquals(ResponseStatus.OK, response.getResponseStatus());
        assertNotNull(userDataService.findObjectEmail("lalala@email.com"));
        assertNotNull(userService.findObjectLogin("validLogin"));
    }

    @Test
    void testRegisterWithInvalidEmail() {
        User invalidUser = new User();
        invalidUser.setLogin("login");
        invalidUser.setPassword("password");
        UserData invalidUserData = new UserData();
        invalidUserData.setEmail("invalidEmail");
        invalidUserData.setPhone("+375297548321");
        invalidUser.setUserData(invalidUserData);
        request.setRequestMessage(gson.toJson(invalidUser));

        User result = signup.register(gson, request, response, userDataService, userService);

        assertNull(result);
        assertEquals(ResponseStatus.BAD_EMAIL, response.getResponseStatus());
        assertEquals("Неправильный формат эл. почты", response.getResponseMessage());
    }

    @Test
    void testRegisterWithInvalidPhone() {
        User invalidUser = new User();
        invalidUser.setLogin("login");
        invalidUser.setPassword("password");
        UserData invalidUserData = new UserData();
        invalidUserData.setEmail("valid1@email.com");
        invalidUserData.setPhone("invalidPhone");
        invalidUser.setUserData(invalidUserData);
        request.setRequestMessage(gson.toJson(invalidUser));

        User result = signup.register(gson, request, response, userDataService, userService);

        assertNull(result);
        assertEquals(ResponseStatus.BAD_PHONE, response.getResponseStatus());
        assertEquals("Неправильный формат номера телефона", response.getResponseMessage());
    }

    @Test
    void testRegisterWithExistingEmail() {
        User userWithExistingEmail = new User();
        userWithExistingEmail.setLogin("login");
        userWithExistingEmail.setPassword("password");
        UserData invalidUserData = new UserData();
        invalidUserData.setFirstName("firstName");
        invalidUserData.setLastName("lastName");
        invalidUserData.setCash(0);
        invalidUserData.setIconURL("https://t3.ftcdn.net/jpg/03/53/11/00/360_F_353110097_nbpmfn9iHlxef4EDIhXB1tdTD0lcWhG9.jpg");
        invalidUserData.setGender("Male");
        invalidUserData.setEmail("existing@email.com");
        invalidUserData.setPhone("+375291375432");
        userWithExistingEmail.setUserData(invalidUserData);
        request.setRequestMessage(gson.toJson(userWithExistingEmail));

        UserData existingUserData = new UserData();
        existingUserData.setFirstName("firstName");
        existingUserData.setLastName("lastName");
        existingUserData.setCash(0);
        existingUserData.setIconURL("https://t3.ftcdn.net/jpg/03/53/11/00/360_F_353110097_nbpmfn9iHlxef4EDIhXB1tdTD0lcWhG9.jpg");
        existingUserData.setGender("Male");
        existingUserData.setEmail("existing@email.com");
        existingUserData.setPhone("+375299605843");
        userDataService.saveObject(existingUserData);

        User result = signup.register(gson, request, response, userDataService, userService);

        assertNull(result);
        assertEquals(ResponseStatus.BAD_EMAIL, response.getResponseStatus());
        assertEquals("Такой адрес уже существует", response.getResponseMessage());
    }

    @Test
    void testRegisterWithExistingPhone() {
        User userWithExistingPhone = new User();
        userWithExistingPhone.setLogin("login");
        userWithExistingPhone.setPassword("password");
        UserData userData = new UserData();
        userData.setFirstName("firstName");
        userData.setLastName("lastName");
        userData.setCash(0);
        userData.setIconURL("https://t3.ftcdn.net/jpg/03/53/11/00/360_F_353110097_nbpmfn9iHlxef4EDIhXB1tdTD0lcWhG9.jpg");
        userData.setGender("Male");
        userData.setEmail("valid@email.com");
        userData.setPhone("+375299605843");
        userWithExistingPhone.setUserData(userData);

        request.setRequestMessage(gson.toJson(userWithExistingPhone));

        UserData existingUserData = new UserData();
        existingUserData.setFirstName("firstName");
        existingUserData.setLastName("lastName");
        existingUserData.setCash(0);
        existingUserData.setIconURL("https://t3.ftcdn.net/jpg/03/53/11/00/360_F_353110097_nbpmfn9iHlxef4EDIhXB1tdTD0lcWhG9.jpg");
        existingUserData.setGender("Male");
        existingUserData.setEmail("existing1@email.com");
        existingUserData.setPhone("+375297685391");

        userDataService.saveObject(existingUserData);

        UserData existingPhone = userDataService.findObjectPhone("+375297685391");

        if (existingPhone != null) {
            User result = signup.register(gson, request, response, userDataService, userService);

            assertNull(result);
            assertEquals(ResponseStatus.BAD_PHONE, response.getResponseStatus());
            assertEquals("Такой номер уже существует", response.getResponseMessage());
        }
    }

    @Test
    void testRegisterWithExistingLogin() {
        User userWithExistingLogin = new User();
        userWithExistingLogin.setLogin("existingLogin");
        userWithExistingLogin.setPassword("password");
        userWithExistingLogin.setRole("User");
        userWithExistingLogin.setBlocked(false);
        UserData userData = new UserData();
        userData.setFirstName("firstName");
        userData.setLastName("lastName");
        userData.setCash(0);
        userData.setIconURL("https://t3.ftcdn.net/jpg/03/53/11/00/360_F_353110097_nbpmfn9iHlxef4EDIhXB1tdTD0lcWhG9.jpg");
        userData.setGender("Male");
        userData.setEmail("valid@email.com");
        userData.setPhone("+375295043854");
        userWithExistingLogin.setUserData(userData);

        request.setRequestMessage(gson.toJson(userWithExistingLogin));

        User existingUser = new User();
        existingUser.setLogin("existingLogin");
        existingUser.setPassword("hashedPassword");
        existingUser.setRole("User");
        existingUser.setBlocked(false);
        UserData existingUserData = new UserData();
        existingUserData.setFirstName("firstName");
        existingUserData.setLastName("lastName");
        existingUserData.setCash(0);
        existingUserData.setIconURL("https://t3.ftcdn.net/jpg/03/53/11/00/360_F_353110097_nbpmfn9iHlxef4EDIhXB1tdTD0lcWhG9.jpg");
        existingUserData.setGender("Male");
        existingUserData.setEmail("email@example.com");
        existingUserData.setPhone("+375294038125");
        existingUser.setUserData(existingUserData);
        userDataService.saveObject(existingUserData);
        userService.saveObject(existingUser);

        User result = signup.register(gson, request, response, userDataService, userService);

        assertNull(result);
        assertEquals(ResponseStatus.BAD_LOGIN, response.getResponseStatus());
        assertEquals("Такой логин уже существует", response.getResponseMessage());
    }

    @Test
    void testRegisterWithEmptyLogin() {
        User emptyLoginUser = new User();
        emptyLoginUser.setLogin("");
        emptyLoginUser.setPassword("password");
        UserData userData = new UserData();
        userData.setFirstName("firstName");
        userData.setLastName("lastName");
        userData.setCash(0);
        userData.setIconURL("https://t3.ftcdn.net/jpg/03/53/11/00/360_F_353110097_nbpmfn9iHlxef4EDIhXB1tdTD0lcWhG9.jpg");
        userData.setGender("Male");
        userData.setEmail("valid@email.com");
        userData.setPhone("+375297592157");
        emptyLoginUser.setUserData(userData);

        request.setRequestMessage(gson.toJson(emptyLoginUser));

        User result = signup.register(gson, request, response, userDataService, userService);

        assertNull(result);
        assertEquals(ResponseStatus.BAD_LOGIN, response.getResponseStatus());
        assertEquals("Логин не может быть пустым", response.getResponseMessage());
    }

    @Test
    void testRegisterWithEmptyPassword() {
        User emptyPasswordUser = new User();
        emptyPasswordUser.setLogin("login");
        emptyPasswordUser.setPassword("");
        UserData userData = new UserData();
        userData.setFirstName("firstName");
        userData.setLastName("lastName");
        userData.setCash(0);
        userData.setIconURL("https://t3.ftcdn.net/jpg/03/53/11/00/360_F_353110097_nbpmfn9iHlxef4EDIhXB1tdTD0lcWhG9.jpg");
        userData.setGender("Male");
        userData.setEmail("valid@email.com");
        userData.setPhone("+375298957312");
        emptyPasswordUser.setUserData(userData);

        request.setRequestMessage(gson.toJson(emptyPasswordUser));

        User result = signup.register(gson, request, response, userDataService, userService);

        assertNull(result);
        assertEquals(ResponseStatus.BAD_PASSWORD, response.getResponseStatus());
        assertEquals("Пароль не может быть пустым", response.getResponseMessage());
    }

    @Test
    void testRegisterWithHashedPassword() {
        User validUser = new User();
        validUser.setLogin("login");
        validUser.setPassword("password");
        validUser.setRole("User");
        validUser.setBlocked(false);
        UserData userData = new UserData();
        userData.setFirstName("firstName");
        userData.setLastName("lastName");
        userData.setCash(0);
        userData.setIconURL("https://t3.ftcdn.net/jpg/03/53/11/00/360_F_353110097_nbpmfn9iHlxef4EDIhXB1tdTD0lcWhG9.jpg");
        userData.setGender("Male");
        userData.setEmail("valid@email.com");
        userData.setPhone("+375298594123");
        validUser.setUserData(userData);
        request.setRequestMessage(gson.toJson(validUser));

        UserData existingEmail = userDataService.findObjectEmail("valid@email.com");
        UserData existingPhone = userDataService.findObjectPhone("+375298594123");
        User existingLogin = userService.findObjectLogin("login");

        if (existingEmail == null && existingPhone == null && existingLogin == null) {
            User result = signup.register(gson, request, response, userDataService, userService);

            assertNotNull(result);
            assertNotEquals("password", result.getPassword());
        }
    }
}