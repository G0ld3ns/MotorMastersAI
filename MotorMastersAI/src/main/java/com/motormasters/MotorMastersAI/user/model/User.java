@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue
    private UUID userId;

    @Column(unique = true)
    private String email;

    private String passwordHash;
    private String role;
}