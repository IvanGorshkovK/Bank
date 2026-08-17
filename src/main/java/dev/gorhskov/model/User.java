package dev.gorhskov.model;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;


public class User {
    private int id;//уникальный идентификатор
    private String login;//логин пользователя
    private List<Account> accounts;//список счетов


    public User(int id, String login) {
        this.login = login;
        this.id = id;
        this.accounts = new ArrayList<>();
    }

    //сеттеры и геттеры
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public List<Account> getAccountList() {
        return accounts;
    }

    public void setAccountList(List<Account> accountList) {
        this.accounts = accountList;
    }

    public void addAccount(Account account) {
        accounts.add(account);
    }

    public void removeAccount(Account account) {
        accounts.remove(account);
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", login='" + login + '\'' +
                ", accountList=" + accounts +
                '}';
    }
}
