import java.util.List;

import services.UsersServices;
import models.Users;
import utils.DBConnection;

public class Main {
    public static void main(String[] args) {
        try {
            Users user = new Users(null, "Jack", "jack@example.com");
            //UsersServices.save(user);
            List<Users> users = UsersServices.findAll();
            System.out.println(user);
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }
}