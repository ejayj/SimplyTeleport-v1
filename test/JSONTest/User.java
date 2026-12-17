import com.google.gson.Gson;

public class User {

    Gson gson = new Gson();
    String json = "{\"name\":\"Bob\", \"age\":25}";

    User user = gson.fromJson(json, User.class);
    System.out.println(user.name); // Outputs: Bob
}
