package RequestBuilder;

import io.restassured.RestAssured;
import io.restassured.response.Response;

import static Commons.BasePath.*;
import static Commons.TestData.*;
import static PayloadBuilder.LoginUserPayload.loginUserPayload;
import static RequestBuilder.RegisterUserRequestBuilder.getRegisteredUserEmail;
import static RequestBuilder.RegisterUserRequestBuilder.getRegisteredUserId;
import static RequestBuilder.RegisterUserRequestBuilder.getRegisteredUserPassword;

public class LoginUserRequestBuilder {

    private static String loggedInToken;
    private static String userApprovalStatus;
    private static String newUserRole;
    private static String newUserEmail;

    // Shared login call, reused for the admin and the newly registered user
    private static Response login(String email, String password){
        return RestAssured.given()
                .log().all()
                .baseUri(BASE_URL)
                .basePath(LOGIN_PATH)
                .header("Content-Type", "application/json")
                .body(loginUserPayload(email, password))
                .post()
                .then()
                .log().all()
                .extract()
                .response();
    }

    public static Response loginUser(){
        Response response = login(adminUsername(), adminPassword());

        loggedInToken = response.jsonPath().getString("data.token");

        return response;

    }

    public static String getLoggedInUserToken(){
        return loggedInToken;

    }

    public static Response approveRegisteredUser(){

        String approveRegisteredUserPath = APPROVE_USER_PATH.replace("{userId}", getRegisteredUserId());

        Response response = RestAssured.given()
                .log().all()
                .baseUri(BASE_URL)
                .basePath(approveRegisteredUserPath)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer "+loggedInToken)
                .put()
                .then()
                .extract()
                .response();

        userApprovalStatus = response.jsonPath().getString("data.approvalStatus");
        return response;

    }

    public static String getUserApprovalStatus(){
        return userApprovalStatus;

    }

    public static Response newlyRegisteredUserLogin(){

        Response response = login(getRegisteredUserEmail(), getRegisteredUserPassword());

        newUserEmail = response.jsonPath().getString("data.user.email");
        newUserRole = response.jsonPath().getString("data.user.role");

        return response;

    }

    public static String getUpdatedNewUserRole(){

        return newUserRole;

    }
}
