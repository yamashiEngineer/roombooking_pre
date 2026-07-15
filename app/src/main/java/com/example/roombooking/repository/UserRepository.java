package com.example.roombooking.repository;

import com.example.roombooking.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * メールアドレスからユーザーを取得します。
     * ログイン認証時のユーザー検索や、新規登録時のメールアドレス重複チェックに使用します。
     * * @param email 検索対象のメールアドレス
     * @return 該当ユーザーが存在すればUser、存在しなければ空のOptional
     */
    Optional<User> findByEmail(String email);
}