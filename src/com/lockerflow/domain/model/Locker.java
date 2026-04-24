package com.lockerflow.domain.model;

import com.lockerflow.domain.behavior.LockerStatus;
import com.lockerflow.domain.behavior.Empty;
import java.util.Optional;

public class Locker {
    private final String id;
    private LockerStatus currentStatus;
    private Parcel parcel;
    private SecurityToken token;

    public Locker(String id) {
        this.id = id;
        this.currentStatus = new Empty();
    }

    public String getId() {
        return id;
    }

    public void changeStatus(LockerStatus newStatus) {
        this.currentStatus = newStatus;
    }
    
    public LockerStatus getCurrentStatus() {
        return currentStatus;
    }

    // Delegación del comportamiento: evita condicionales if-else
    public void deposit(Parcel incomingParcel) {
        currentStatus.performDeposit(this, incomingParcel);
    }

    public void withdraw(String securityCode) {
        currentStatus.performWithdrawal(this, securityCode);
    }

    public void reportDamage() {
        currentStatus.reportIssue(this);
    }

    public void setParcel(Parcel parcel) {
        this.parcel = parcel;
    }

    public Optional<Parcel> getParcel() {
        return Optional.ofNullable(parcel);
    }

    public void setToken(SecurityToken token) {
        this.token = token;
    }

    public Optional<SecurityToken> getTokenOpt() {
        return Optional.ofNullable(token);
    }
    
    public SecurityToken getToken() {
        return token;
    }
    
    @Override
    public String toString() {
        return id + " - " + currentStatus.getStatusName();
    }
}
