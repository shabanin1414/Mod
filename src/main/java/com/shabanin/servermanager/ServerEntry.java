package com.shabanin.servermanager;

public class ServerEntry {
    public String name = "";
    public String address = "";
    public String password = "";
    public String notes = "";

    public String title() {
        if (!name.isBlank()) return name;
        return address.isBlank() ? "Без названия" : address;
    }
}
