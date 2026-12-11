package Commons;

import com.github.javafaker.Faker;
import org.testng.annotations.Test;

import java.util.Locale;

public class TestData {


    private static final Faker faker = new Faker();


    public static String generateFirstName(){
        return faker.name().firstName();

    }

    public static String generateLastName(){
        return faker.name().lastName();

    }

    public static String generateEmail(){
        return faker.internet().emailAddress();

    }

    public static String generatePassword(){

        return "@12345678";

    }

    public static String groupID = "02215ab2-c57b-43e0-89f8-7538977ffda3";

    public static String adminUsername(){
        return "admin@gmail.com";

    }

    public static String adminPassword(){
        return "@12345678";

    }
    public static String adminRole(){
        return "admin";

    }




}
