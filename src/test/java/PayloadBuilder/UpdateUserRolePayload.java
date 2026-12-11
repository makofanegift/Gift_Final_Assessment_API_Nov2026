package PayloadBuilder;

import org.json.simple.JSONObject;

public class UpdateUserRolePayload {

    public static JSONObject updateUserRolePayload(String role){

        JSONObject payload = new JSONObject();
        payload.put("role", role);

        return payload;

    }
}
