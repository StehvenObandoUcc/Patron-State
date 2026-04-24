import com.lockerflow.application.LockerRegistry;
import com.lockerflow.infrastructure.storage.LockerRepository;
import com.lockerflow.infrastructure.storage.UserRepository;
import com.lockerflow.presentation.WebServer;

public class Main {
    public static void main(String[] args) {
        try {
            LockerRepository repo = new LockerRepository(5); // 5 lockers por defecto
            UserRepository userRepo = new UserRepository(); // Usuarios base inicializados
            LockerRegistry registry = new LockerRegistry(repo, userRepo);
            
            WebServer server = new WebServer(registry, userRepo);
            server.start(8080);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
