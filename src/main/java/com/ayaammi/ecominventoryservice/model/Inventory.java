package com.ayaammi.ecominventoryservice.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Inventory {
    @Id
    private String skuCode;
    private int quantity;

    public Inventory(){}

    public Inventory(String skuCode, int quantity){
        this.skuCode = skuCode;
        this.quantity = quantity;
    }

    public String getSkuCode(){return skuCode;}
    public void setSkuCode(String skuCode){this.skuCode = skuCode;}

    public int getQuantity(){return quantity;}
    public void setQuantity(int quantity){this.quantity = quantity;}
}
