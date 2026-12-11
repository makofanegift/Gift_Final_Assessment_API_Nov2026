package RequestBuilder;

import io.restassured.RestAssured;
import io.restassured.response.Response;

import java.awt.image.AbstractMultiResolutionImage;

import static Commons.BasePath.BASE_URL;
import static Commons.BasePath.USER_ROLE_PATH;
import static Commons.TestData.adminRole;
import static PayloadBuilder.UpdateUserRolePayload.updateUserRolePayload;
import static RequestBuilder.LoginUserRequestBuilder.getLoggedInUserToken;
import static RequestBuilder.RegisterUserRequestBuilder.getRegisteredUserId;

public class UpdateUserRoleRequestBuilder {

    private static String updatedUserRoleMessage;

    public static Response userRole(){
        String role = adminRole();
        String updateUserRolePath = USER_ROLE_PATH.replace("{userId}", getRegisteredUserId());

        Response response = RestAssured.given()
                .log().all()
                .baseUri(BASE_URL)
                .basePath(updateUserRolePath)
                .header("Authorization", "Bearer "+getLoggedInUserToken())
                .body(updateUserRolePayload(role))
                .put()
                .then()
                .log().all()
                .extract()
                .response();

        updatedUserRoleMessage = response.jsonPath().getString("message");
        return response;

    }
    public static String getUpdatedUserRoleMessage(){
        return updatedUserRoleMessage;

    }
}
