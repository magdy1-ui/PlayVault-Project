package service;

import entity.*;
import exception.BusinessException;
import repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Set;

@Service
public class GameImageService {
    private static final Set<String> TYPES = Set.of("image/png", "image/jpeg", "image/webp", "image/gif");
    private static final long MAX_BYTES = 3L * 1024 * 1024;
    private final GameRepository games;
    private final GameImageRepository images;

    public GameImageService(GameRepository games, GameImageRepository images) { this.games = games; this.images = images; }

    @Transactional
    public void setImage(Long gameId, MultipartFile file) {
        if (file == null || file.isEmpty()) throw new BusinessException(HttpStatus.BAD_REQUEST, "Choose an image file");
        if (!TYPES.contains(file.getContentType())) throw new BusinessException(HttpStatus.BAD_REQUEST, "Image must be PNG, JPG, WEBP or GIF");
        if (file.getSize() > MAX_BYTES) throw new BusinessException(HttpStatus.BAD_REQUEST, "Image is too large (max 3 MB)");
        Game g = games.findById(gameId).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Game not found"));
        try {
            images.save(new GameImage(gameId, file.getContentType(), file.getBytes()));
        } catch (IOException e) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Could not read the image");
        }
        g.markImage();
    }

    public GameImage getImage(Long gameId) {
        return images.findById(gameId).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Image not found"));
    }
}
