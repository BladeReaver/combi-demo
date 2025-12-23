package nl.romkema.combi_demo.backend.api;

import nl.romkema.combi_demo.backend.model.User;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UsersController implements UsersApi {

    @Override
    public ResponseEntity<User> getUserById(String id) {
        if ("123".equals(id)) {
            User user = new User();
            user.setId("123");
            user.setName("Alice");
            return ResponseEntity.ok(user);
        }

        return ResponseEntity.notFound().build();
    }
}
