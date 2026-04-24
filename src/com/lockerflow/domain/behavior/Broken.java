package com.lockerflow.domain.behavior;

import com.lockerflow.domain.model.Locker;
import com.lockerflow.domain.model.Parcel;

public class Broken implements LockerStatus {

    @Override
    public void performDeposit(Locker locker, Parcel parcel) {
        throw new IllegalStateException("El casillero está dañado y fuera de servicio.");
    }

    @Override
    public void performWithdrawal(Locker locker, String tokenCode) {
        throw new IllegalStateException("El casillero está dañado. Comuníquese con soporte.");
    }

    @Override
    public void reportIssue(Locker locker) {
        // Ya está roto
    }
    
    @Override
    public String getStatusName() {
        return "Dañado";
    }
}
