package com.crowdfunding.model;

/**
 * POJO-модель таблицы crowdfunding.authors
 */
public class Author {
    private int authorId;
    private String name;
    private String email;
    private String phone;

    // Конструктор для создания нового автора (без id — он сгенерируется БД)
    public Author(String name, String email, String phone) {
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    // Конструктор для чтения из БД (с id)
    public Author(int authorId, String name, String email, String phone) {
        this.authorId = authorId;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    // Геттеры и сеттеры
    public int getAuthorId()              { return authorId; }
    public void setAuthorId(int authorId) { this.authorId = authorId; }
    public String getName()               { return name; }
    public void setName(String name)      { this.name = name; }
    public String getEmail()              { return email; }
    public void setEmail(String email)    { this.email = email; }
    public String getPhone()              { return phone; }
    public void setPhone(String phone)    { this.phone = phone; }

    @Override
    public String toString() {
        return String.format("Author{id=%d, name='%s', email='%s', phone='%s'}",
                authorId, name, email, phone);
    }
}
