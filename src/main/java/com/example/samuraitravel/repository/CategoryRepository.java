package com.example.samuraitravel.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.samuraitravel.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Integer> {
    // 必要に応じてカスタムメソッド追加可（例: 名前検索など）
}
