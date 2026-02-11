import java.time.LocalDate;
import java.util.Objects;

interface UserRepository {
    void save(User user);
}

class User {
    private final String username;
    private final String password;
    private final String nip;
    private final LocalDate birthDate;

    public User(String username, String password, String nip, LocalDate birthDate) {
        this.username = username;
        this.password = password;
        this.nip = nip;
        this.birthDate = birthDate;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getNip() {
        return nip;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }
}

class UserValidator {
    public boolean isPasswordValid(String password) {
        return password != null && password.length() >= 8;
    }

    public boolean isDateValid(LocalDate date) {
        return date != null && !date.isAfter(LocalDate.now());
    }

    public boolean isNipValid(String nip) {
        if (nip == null || !nip.matches("\\d{10}")) return false;
        int[] weights = {6, 5, 7, 2, 3, 4, 5, 6, 7};
        int sum = 0;
        for (int i = 0; i < 9; i++) {
            sum += Character.getNumericValue(nip.charAt(i)) * weights[i];
        }
        int control = sum % 11;
        return control == Character.getNumericValue(nip.charAt(9));
    }

    public void validate(User user) {
        if (!isPasswordValid(user.getPassword())) {
            throw new IllegalArgumentException("Invalid password");
        }
        if (!isDateValid(user.getBirthDate())) {
            throw new IllegalArgumentException("Invalid date");
        }
        if (!isNipValid(user.getNip())) {
            throw new IllegalArgumentException("Invalid NIP");
        }
    }
}

class UserService {
    private final UserRepository repository;
    private final UserValidator validator;

    public UserService(UserRepository repository, UserValidator validator) {
        this.repository = repository;
        this.validator = validator;
    }

    public void register(User user) {
        validator.validate(user);
        repository.save(user);
    }
}

class UserController {
    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    public boolean saveUser(User user) {
        try {
            service.register(user);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}

public class Main {
    public static void main(String[] args) {
        System.out.println("MVC Test Example");
    }
}
