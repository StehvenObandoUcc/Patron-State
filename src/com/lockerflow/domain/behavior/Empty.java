package com.lockerflow.domain.behavior;

import com.lockerflow.domain.model.Locker;
import com.lockerflow.domain.model.Parcel;

public class Empty implements LockerStatus {

    @Override
    public void performDeposit(Locker locker, Parcel parcel) {
        throw new IllegalStateException("El casillero vacío primero debe ser reservado para depositar.");
    }

    @Override
    public void performWithdrawal(Locker locker, String tokenCode) {
        throw new IllegalStateException("El casillero está vacío. No hay paquete para retirar.");
    }

    @Override
    public void reportIssue(Locker locker) {
        locker.changeStatus(new Broken());
    }
    
    @Override
    public String getStatusName() {
        return "Vacío";
    }
}
