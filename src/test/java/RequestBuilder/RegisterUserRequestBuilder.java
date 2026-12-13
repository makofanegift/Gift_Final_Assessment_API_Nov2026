package RequestBuilder;

import io.restassured.RestAssured;
import io.restassured.response.Response;


import static Commons.BasePath.BASE_URL;
import static Commons.BasePath.REGISTER_PATH;
import static Commons.TestData.*;
import static PayloadBuilder.RegisterUserPayload.registerUserPayload;

public class RegisterUserRequestBuilder {

    private static String registeredUserId;
    private static String registeredUserEmail;
    private static String registeredUserPassword;

    public static Response registerUser(){
        String firstName = generateFirstName();
        String lastName = generateLastName();
        String email = generateEmail();
        String password = generatePassword();
        String confirmPassword = generatePassword();

        Response response = RestAssured.given()
                .log().all()
                .baseUri(BASE_URL)
                .basePath(REGISTER_PATH)
                .header("Content-Type", "application/json")
                .body(registerUserPayload(firstName, lastName, email, password,confirmPassword, groupID))
                .post()
                .then()
                .log().all()
                .extract()
                .response();

        registeredUserId = response.jsonPath().getString("data.id");
        // Keep the credentials used at registration so the new user can log in later
        registeredUserEmail = email;
        registeredUserPassword = password;
        return response;

    }

    public static String getRegisteredUserEmail(){
        return registeredUserEmail;
    }

    public static String getRegisteredUserPassword(){
        return registeredUserPassword;
    }

    public static String getRegisteredUserId(){
        return registeredUserId;

    }


}
