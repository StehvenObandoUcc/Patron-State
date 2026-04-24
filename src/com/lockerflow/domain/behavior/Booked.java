package com.lockerflow.domain.behavior;

import com.lockerflow.domain.model.Locker;
import com.lockerflow.domain.model.Parcel;
import com.lockerflow.domain.model.SecurityToken;

public class Booked implements LockerStatus {

    @Override
    public void performDeposit(Locker locker, Parcel parcel) {
        locker.setParcel(parcel);
        SecurityToken token = new SecurityToken(); // Generates token automatically
        locker.setToken(token);
        locker.changeStatus(new Loaded());
    }

    @Override
    public void performWithdrawal(Locker locker, String tokenCode) {
        throw new IllegalStateException("El casillero fue reservado pero aún no tiene paquete.");
    }

    @Override
    public void reportIssue(Locker locker) {
        locker.changeStatus(new Broken());
    }
    
    @Override
    public String getStatusName() {
        return "Reservado";
    }
}
