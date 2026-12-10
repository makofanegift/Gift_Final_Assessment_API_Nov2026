package RequestBuilder;

import io.restassured.RestAssured;
import io.restassured.response.Response;


import static Commons.BasePath.BASE_URL;
import static Commons.BasePath.REGISTER_PATH;
import static Commons.TestData.*;
import static PayloadBuilder.RegisterUserPayload.registerUserPayload;

public class RegisterUserRequestBuilder {

    private static String registeredUserId;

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
        return response;

    }

    public static String getRegisteredUserId(){
        return registeredUserId;

    }


}
