package amitab.cupcake.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NegativeOrZero;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Builder
@RequiredArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "store")
public class Store {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner;

    @Column(name = "name", length = 250, nullable = false)
    private String name;

    @Column(name = "slug", nullable = false, columnDefinition = "TEXT")
    private String slug;

    @Column(name = "avatar", nullable = false, columnDefinition = "TEXT")
    private String avatar;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    private void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    private void onUpdate() {
        updatedAt = Instant.now();
    }
}
