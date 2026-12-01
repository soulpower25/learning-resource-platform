package com.edushare.controller;

import com.edushare.common.Result;
import com.edushare.entity.Category;
import com.edushare.entity.Tag;
import com.edushare.security.PublicApi;
import com.edushare.service.CatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CatalogController {

    private final CatalogService catalogService;

    @PublicApi
    @GetMapping("/api/categories")
    public Result<List<Category>> categories() {
        return Result.ok(catalogService.categories());
    }

    @PublicApi
    @GetMapping("/api/tags/hot")
    public Result<List<Tag>> hotTags(@RequestParam(defaultValue = "12") int limit) {
        return Result.ok(catalogService.hotTags(limit));
    }
}
