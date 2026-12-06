package service;

import client.CatalogClient;
import dto.OptionInfo;
import exception.BusinessException;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/** Wraps the Catalog Feign client and turns its failures into clear API errors (NFR-08). */
@Component
public class CatalogLookup {
    private final CatalogClient client;
    public CatalogLookup(CatalogClient client) { this.client = client; }

    public OptionInfo option(Long id) {
        try {
            return client.getOption(id);
        } catch (FeignException.NotFound e) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "Product option " + id + " not found");
        } catch (Exception e) {
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, "Catalog service is unavailable, try again later");
        }
    }
}
