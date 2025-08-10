package com.example.samuraitravel.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.samuraitravel.entity.Category;
import com.example.samuraitravel.repository.CategoryRepository;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    // コンストラクタインジェクション（Springが自動で入れてくれます）
    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    // カテゴリ一覧を取得
    public List<Category> findAll() {
        return categoryRepository.findAll();
    }
}
