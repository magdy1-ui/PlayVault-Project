package entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "games")
public class Game {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 150) private String name;
    @Column(columnDefinition = "TEXT") private String description;
    @Column(name = "has_image", nullable = false) private boolean hasImage = false;
    @ManyToOne(optional = false) @JoinColumn(name = "category_id") private Category category;
    @Enumerated(EnumType.STRING) @Column(name = "compatibility", nullable = false, length = 10)
    private ConsoleCompatibility compatibility = ConsoleCompatibility.BOTH;
    @Column(nullable = false) private boolean active = true;
    @OneToMany(mappedBy = "game") private List<ProductOption> options = new ArrayList<>();

    protected Game() {}
    public Game(String name, String description, Category category, ConsoleCompatibility compatibility) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.compatibility = compatibility == null ? ConsoleCompatibility.BOTH : compatibility;
    }
    public void update(String name, String description, Category category, ConsoleCompatibility compatibility) {
        this.name = name;
        this.description = description;
        this.category = category;
        if (compatibility != null) this.compatibility = compatibility;
    }
    public void activate() { this.active = true; }
    public void deactivate() { this.active = false; }   // soft delete: order history keeps its gameId (BR-14)

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public boolean isHasImage() { return hasImage; }
    public void markImage() { this.hasImage = true; }
    public Category getCategory() { return category; }
    public ConsoleCompatibility getCompatibility() { return compatibility == null ? ConsoleCompatibility.BOTH : compatibility; }
    public boolean isActive() { return active; }
    public List<ProductOption> getOptions() { return options; }
}
