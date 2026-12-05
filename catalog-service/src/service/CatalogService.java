package service;

import client.InventoryClient;
import dto.*;
import entity.*;
import exception.BusinessException;
import repository.*;
import jakarta.persistence.criteria.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class CatalogService {
    private static final Logger log = LoggerFactory.getLogger(CatalogService.class);
    private final CategoryRepository categories;
    private final GameRepository games;
    private final ProductOptionRepository options;
    private final InventoryClient inventory;

    public CatalogService(CategoryRepository c, GameRepository g, ProductOptionRepository o, InventoryClient i) {
        this.categories = c; this.games = g; this.options = o; this.inventory = i;
    }

    private BusinessException notFound(String what) { return new BusinessException(HttpStatus.NOT_FOUND, what + " not found"); }

    // ---------------- categories (FR-10) ----------------
    public List<CategoryResponse> listCategories() { return categories.findAll().stream().map(CategoryResponse::from).toList(); }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest r) {
        if (categories.existsByName(r.name())) throw new BusinessException(HttpStatus.CONFLICT, "Category name already exists");
        return CategoryResponse.from(categories.save(new Category(r.name(), r.description())));
    }

    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest r) {
        Category c = categories.findById(id).orElseThrow(() -> notFound("Category"));
        if (!c.getName().equals(r.name()) && categories.existsByName(r.name()))
            throw new BusinessException(HttpStatus.CONFLICT, "Category name already exists");
        c.update(r.name(), r.description());
        return CategoryResponse.from(c);
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category c = categories.findById(id).orElseThrow(() -> notFound("Category"));
        if (games.existsByCategoryId(id)) throw new BusinessException(HttpStatus.CONFLICT, "Category still has games");
        categories.delete(c);
    }

    // ---------------- availability from Inventory Service (FR-13) ----------------
    private Map<Long, Long> availability(Collection<Long> ids) {
        if (ids.isEmpty()) return Map.of();
        try {
            return inventory.availability(new ArrayList<>(ids));
        } catch (Exception e) {              // NFR-08: degrade gracefully when inventory is down
            log.warn("Inventory service unavailable: {}", e.getMessage());
            return null;
        }
    }

    private GameResponse toResponse(Game g, boolean publicView, Map<Long, Long> avail) {
        List<OptionResponse> opts = g.getOptions().stream()
                .filter(o -> !publicView || o.isActive())
                .map(o -> OptionResponse.from(o, avail == null ? null : avail.getOrDefault(o.getId(), 0L) > 0))
                .toList();
        return new GameResponse(g.getId(), g.getName(), g.getDescription(), g.isHasImage(),
                g.getCategory().getId(), g.getCategory().getName(), g.getCompatibility(), g.isActive(), opts);
    }

    private List<GameResponse> toResponses(List<Game> list, boolean publicView) {
        List<Long> ids = list.stream().flatMap(g -> g.getOptions().stream()).map(ProductOption::getId).toList();
        Map<Long, Long> avail = availability(ids);
        return list.stream().map(g -> toResponse(g, publicView, avail)).toList();
    }

    // ---------------- games (FR-06..09) ----------------
    public List<GameResponse> search(String search, Long categoryId, Platform platform, AccountType type, boolean publicView) {
        Specification<Game> spec = (root, q, cb) -> {
            q.distinct(true);
            List<Predicate> p = new ArrayList<>();
            if (publicView) p.add(cb.isTrue(root.get("active")));
            if (search != null && !search.isBlank()) p.add(cb.like(cb.lower(root.get("name")), "%" + search.toLowerCase() + "%"));
            if (categoryId != null) p.add(cb.equal(root.get("category").get("id"), categoryId));
            if (platform != null || type != null) {
                Join<Game, ProductOption> o = root.join("options");
                p.add(cb.isTrue(o.get("active")));
                if (platform != null) p.add(cb.equal(o.get("platform"), platform));
                if (type != null) p.add(cb.equal(o.get("accountType"), type));
            }
            return cb.and(p.toArray(new Predicate[0]));
        };
        return toResponses(games.findAll(spec), publicView);
    }

    public GameResponse getGame(Long id, boolean publicView) {
        Game g = games.findById(id).orElseThrow(() -> notFound("Game"));
        if (publicView && !g.isActive()) throw notFound("Game");
        return toResponses(List.of(g), publicView).get(0);
    }

    @Transactional
    public GameResponse createGame(GameRequest r) {
        Category c = categories.findById(r.categoryId()).orElseThrow(() -> notFound("Category"));
        return toResponse(games.save(new Game(r.name(), r.description(), c, r.compatibility())), false, Map.of());
    }

    @Transactional
    public GameResponse updateGame(Long id, GameRequest r) {
        Game g = games.findById(id).orElseThrow(() -> notFound("Game"));
        Category c = categories.findById(r.categoryId()).orElseThrow(() -> notFound("Category"));
        g.update(r.name(), r.description(), c, r.compatibility());
        return toResponse(g, false, Map.of());
    }

    @Transactional
    public GameResponse setGameActive(Long id, boolean active) {
        Game g = games.findById(id).orElseThrow(() -> notFound("Game"));
        if (active) g.activate(); else g.deactivate();
        return toResponse(g, false, Map.of());
    }

    // ---------------- product options & pricing (FR-11, FR-12) ----------------
    @Transactional
    public OptionResponse addOption(Long gameId, OptionRequest r) {
        Game g = games.findById(gameId).orElseThrow(() -> notFound("Game"));
        if (!g.getCompatibility().supports(r.platform()))
            throw new BusinessException(HttpStatus.BAD_REQUEST, "This game is only compatible with " + g.getCompatibility());
        if (options.existsByGameIdAndPlatformAndAccountType(gameId, r.platform(), r.accountType()))
            throw new BusinessException(HttpStatus.CONFLICT, "This game already has that platform / account type option");
        return OptionResponse.from(options.save(new ProductOption(g, r.platform(), r.accountType(), r.price())), null);
    }

    public OptionResponse getOption(Long id) {
        ProductOption o = options.findById(id).orElseThrow(() -> notFound("Product option"));
        Map<Long, Long> a = availability(List.of(id));
        return OptionResponse.from(o, a == null ? null : a.getOrDefault(id, 0L) > 0);
    }

    @Transactional
    public OptionResponse changePrice(Long id, PriceRequest r) {
        ProductOption o = options.findById(id).orElseThrow(() -> notFound("Product option"));
        o.changePrice(r.price());
        return OptionResponse.from(o, null);
    }

    @Transactional
    public OptionResponse setOptionActive(Long id, boolean active) {
        ProductOption o = options.findById(id).orElseThrow(() -> notFound("Product option"));
        if (active) o.activate(); else o.deactivate();
        return OptionResponse.from(o, null);
    }
}
