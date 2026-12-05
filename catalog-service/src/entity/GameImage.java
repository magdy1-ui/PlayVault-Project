package entity;

import jakarta.persistence.*;

/** The cover picture of a game, stored in the catalog database (kept apart from games so lists stay light). */
@Entity
@Table(name = "game_images")
public class GameImage {
    @Id @Column(name = "game_id") private Long gameId;
    @Column(name = "content_type", nullable = false, length = 50) private String contentType;
    @Lob @Column(nullable = false, columnDefinition = "LONGBLOB") private byte[] data;

    protected GameImage() {}
    public GameImage(Long gameId, String contentType, byte[] data) { this.gameId = gameId; this.contentType = contentType; this.data = data; }
    public String getContentType() { return contentType; }
    public byte[] getData() { return data; }
}
