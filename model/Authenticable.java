package model;

public interface Authenticable {
    boolean authenticate(String password);
}